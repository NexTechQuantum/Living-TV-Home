package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Private fork effect: the Mangekyo patterns turn inside the wallpaper's original irises. */
public final class EyeTrackerView extends View {
    private Bitmap wallpaper;
    private Bitmap inosukePlate;
    private Bitmap inosukeHeadLayer;
    private int loadedImage;
    private String previewDesign;
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint maskPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Bitmap leftMask;
    private final Bitmap rightMask;
    private final Bitmap hairMask;
    private final Bitmap sharinganSymbol;
    private final Bitmap mangekyoSymbol;
    private float gazeX;
    private float gazeY = 0.35f;
    private ValueAnimator animator;
    private float sensingTargetX = 836f;
    private float sensingTargetY = 760f;
    private final Paint sensingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Bitmap mistPuff;
    private float mistTime;
    private float mistDirection;
    private long lastMistFrame;

    public EyeTrackerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        leftMask = BitmapFactory.decodeResource(getResources(), R.drawable.itachi_left_mask);
        rightMask = BitmapFactory.decodeResource(getResources(), R.drawable.itachi_right_mask);
        hairMask = BitmapFactory.decodeResource(getResources(), R.drawable.itachi_hair_mask);
        sharinganSymbol = BitmapFactory.decodeResource(getResources(), R.drawable.itachi_sharingan_symbol);
        mangekyoSymbol = BitmapFactory.decodeResource(getResources(), R.drawable.itachi_mangekyo_symbol);
        maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        ringPaint.setColor(0x50180308);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(1.3f);
    }

    void setPreviewDesign(String id) {
        previewDesign = id;
        invalidate();
    }

    void trackDockPosition(int position, int columns) {
        if (position < 0 || position >= columns || columns < 2) return;
        senseAt((position + 0.5f) * 1672f / columns, 760f);
        track(position * 2f / (columns - 1f) - 1f, 0.35f);
    }

    void trackTopPosition(int position) {
        senseAt(1190f + Math.max(0, Math.min(2, position)) * 170f, 145f);
        track(0.35f + Math.max(0, Math.min(2, position)) * 0.32f, -0.8f);
    }

    void trackScreenPoint(float x, float y) {
        if (getWidth() == 0 || getHeight() == 0) return;
        float sourceW = 1672f, sourceH = 941f;
        float scale = Math.max(getWidth() / sourceW, getHeight() / sourceH);
        float left = (getWidth() - sourceW * scale) / 2f;
        float top = (getHeight() - sourceH * scale) / 2f;
        senseAt((x - left) / scale, (y - top) / scale);
        track(Math.max(-1f, Math.min(1f, (x / getWidth() - .5f) * 2f)),
                Math.max(-1f, Math.min(1f, (y / getHeight() - .5f) * 2f)));
    }

    private void senseAt(float x, float y) {
        String id = previewDesign == null ? DesignCatalog.selected(getContext()) : previewDesign;
        if (!DesignCatalog.INOSUKE.equals(id)) return;
        sensingTargetX = x;
        sensingTargetY = y;
        invalidate();
    }

    private void track(float x, float y) {
        float fromX = gazeX, fromY = gazeY;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(360L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            gazeX = fromX + (x - fromX) * t;
            gazeY = fromY + (y - fromY) * t;
            invalidate();
        });
        animator.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        DesignCatalog.Design design = DesignCatalog.find(previewDesign == null
                ? DesignCatalog.selected(getContext()) : previewDesign);
        if (design == null) {
            if (wallpaper != null) { wallpaper.recycle(); wallpaper = null; loadedImage = 0; }
            return;
        }
        if (loadedImage != design.image) {
            if (wallpaper != null) wallpaper.recycle();
            wallpaper = BitmapFactory.decodeResource(getResources(), design.image);
            loadedImage = design.image;
        }
        if (wallpaper == null || getWidth() == 0 || getHeight() == 0) return;
        float sourceW = wallpaper.getWidth(), sourceH = wallpaper.getHeight();
        float scale = Math.max(getWidth() / sourceW, getHeight() / sourceH);
        canvas.save();
        canvas.translate((getWidth() - sourceW * scale) / 2f,
                (getHeight() - sourceH * scale) / 2f);
        canvas.scale(scale, scale);
        if (DesignCatalog.INOSUKE.equals(design.id)) {
            if (inosukePlate == null) {
                inosukePlate = BitmapFactory.decodeResource(getResources(), R.drawable.inosuke_clean_plate);
                inosukeHeadLayer = BitmapFactory.decodeResource(getResources(), R.drawable.inosuke_head_alpha);
            }
            canvas.drawBitmap(inosukePlate, 0f, 0f, bitmapPaint);
            drawInosukeMotion(canvas);
        } else {
            canvas.drawBitmap(wallpaper, 0f, 0f, bitmapPaint);
        }
        if (design.ninjaEyes) {
            if (DesignCatalog.NINJA_CLASSIC.equals(design.id)) {
                drawEye(canvas, 587f, 367f, 23f, 20f, false, leftMask, 562f, 344f);
                drawEye(canvas, 895f, 327f, 32f, -12f, false, rightMask, 859f, 299f);
            } else {
                drawEye(canvas, 587f, 367f, 23f, 20f, true, leftMask, 562f, 344f);
                drawEye(canvas, 895f, 327f, 32f, -12f, true, rightMask, 859f, 299f);
            }
            drawRightHair(canvas);
        }
        canvas.restore();
    }

    private void drawInosukeMotion(Canvas canvas) {
        drawInosukeMist(canvas);
        // Rotate the transparent head layer over the clean plate.
        int layer = canvas.saveLayer(440f, 0f, 1270f, 690f, null);
        canvas.save();
        canvas.translate(gazeX * 15f, (gazeY - 0.35f) * 13f);
        canvas.rotate(-gazeX * 4f, 865f, 265f);
        canvas.drawBitmap(inosukeHeadLayer, 0f, 0f, bitmapPaint);
        canvas.restore();
        canvas.restoreToCount(layer);
        drawFocusMist(canvas);

    }

    private void drawFocusMist(Canvas canvas) {
        if (sensingTargetY < 500f || mistPuff == null) return;
        boolean left = sensingTargetX < 836f;
        float originX = left ? 535f : 1180f;
        float destinationX = left
                ? Math.max(140f, Math.min(610f, sensingTargetX))
                : Math.max(1130f, Math.min(1540f, sensingTargetX));
        for (int i = 0; i < 16; i++) {
            float phase = (mistTime * (0.25f + i * .006f) + i * .103f) % 1f;
            float travel = phase * phase * (3f - 2f * phase);
            float x = originX + (destinationX - originX) * travel
                    + (float) Math.sin(mistTime * .9f + i * 2.4f) * 22f;
            float y = 590f + (650f - 590f) * travel
                    + (float) Math.sin(i * 2.1f + mistTime * .65f) * 24f;
            float radius = 96f + i % 3 * 24f;
            float fade = Math.min(1f, Math.min(phase * 5f, (1f - phase) * 4f));
            sensingPaint.setAlpha((int) (235f * fade));
            canvas.drawBitmap(mistPuff, null,
                    new RectF(x - radius, y - radius * .4f,
                            x + radius, y + radius * .4f), sensingPaint);
        }
        sensingPaint.setAlpha(255);
    }

    private void drawInosukeMist(Canvas canvas) {
        if (mistPuff == null) {
            mistPuff = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
            Canvas puffCanvas = new Canvas(mistPuff);
            Paint puffPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            puffPaint.setShader(new RadialGradient(64f, 64f, 63f,
                    new int[]{0x6034cfff, 0x323ccaff, 0x003ccaff},
                    new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
            puffCanvas.drawCircle(64f, 64f, 63f, puffPaint);
        }
        long now = SystemClock.uptimeMillis();
        float dt = lastMistFrame == 0 ? 0f : Math.min(0.06f, (now - lastMistFrame) / 1000f);
        lastMistFrame = now;
        mistTime += dt;
        float desired = Math.max(-1f, Math.min(1f, (sensingTargetX - 836f) / 750f));
        mistDirection += (desired - mistDirection) * Math.min(1f, dt * 2.5f);
        // Two low banks drift behind the head. Each puff moves independently;
        // focus bends the whole field without creating a rigid beam.
        for (int i = 0; i < 18; i++) {
            float lane = i < 9 ? -1f : 1f;
            int n = i % 9;
            float phase = (mistTime * (0.13f + n * 0.011f) + n * 0.173f + (lane > 0 ? .31f : 0f)) % 1f;
            float x = 836f + lane * (245f + n * 23f)
                    + mistDirection * phase * 185f
                    + (float) Math.sin(mistTime * .7f + i * 1.8f) * 29f;
            float y = 520f + n * 35f - phase * 150f
                    + (float) Math.sin(mistTime * .55f + i * 1.3f) * 17f;
            float radius = 105f + (i % 4) * 24f;
            float fade = Math.min(1f, Math.min(phase * 5f, (1f - phase) * 5f));
            sensingPaint.setAlpha((int) (125f * fade));
            canvas.drawBitmap(mistPuff, null,
                    new RectF(x - radius, y - radius * .55f,
                            x + radius, y + radius * .55f), sensingPaint);
        }
        sensingPaint.setAlpha(255);
        postInvalidateDelayed(33L);
    }


    /** Restore exactly the foreground strand selected in the owner's PSD. */
    private void drawRightHair(Canvas canvas) {
        int layer = canvas.saveLayer(855f, 272f, 880f, 404f, null);
        canvas.drawBitmap(wallpaper, 0f, 0f, bitmapPaint);
        canvas.drawBitmap(hairMask, 855f, 272f, maskPaint);
        canvas.restoreToCount(layer);
    }

    /** Both designs use the exact alpha masks painted by the owner in Photopea. */
    private void drawEye(Canvas canvas, float cx, float cy, float radius, float tilt,
                         boolean mangekyo, Bitmap eyeMask, float maskX, float maskY) {
        int layer = canvas.saveLayer(maskX, maskY,
                maskX + eyeMask.getWidth(), maskY + eyeMask.getHeight(), null);
        canvas.save();
        // The source irises follow the slanted eyelids, rather than facing the screen flat.
        canvas.rotate(tilt, cx, cy);
        canvas.scale(1f, 0.82f, cx, cy);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        // Gaze is specified in wallpaper coordinates, so both eyes look in the same
        // on-screen direction despite their different perspective rotations.
        float theta = (float) Math.toRadians(tilt);
        float screenX = gazeX * 4f, screenY = gazeY * 2.5f;
        float px = cx + (float) Math.cos(theta) * screenX
                + (float) Math.sin(theta) * screenY;
        float py = cy + (-(float) Math.sin(theta) * screenX
                + (float) Math.cos(theta) * screenY) / 0.82f;
        float fillRadius = cx < 700f ? 34f : 43f;
        paint.setShader(new RadialGradient(cx, cy, fillRadius,
                new int[]{0xEEDF281C, 0xDDB9090A, 0xAA4F0208},
                new float[]{0f, 0.50f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, fillRadius, paint);
        paint.setShader(null);
        Path iris = new Path();
        iris.addCircle(cx, cy, radius * 0.88f, Path.Direction.CW);
        canvas.clipPath(iris);
        canvas.save();
        canvas.translate(px, py);
        if (mangekyo) canvas.rotate(gazeX * 40f + gazeY * 7f);
        float symbolRadius = radius * (mangekyo ? 0.69f : 0.85f);
        canvas.drawBitmap(mangekyo ? mangekyoSymbol : sharinganSymbol, null,
                new RectF(-symbolRadius, -symbolRadius, symbolRadius, symbolRadius), bitmapPaint);
        // A vector outline stays continuous after the detailed symbol is reduced to TV-eye size.
        canvas.drawCircle(0f, 0f, symbolRadius * (mangekyo ? 0.97f : 0.80f), ringPaint);
        canvas.restore();
        canvas.restore();
        canvas.drawBitmap(eyeMask, maskX, maskY, maskPaint);
        canvas.restoreToCount(layer);
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        lastMistFrame = 0L;
        super.onDetachedFromWindow();
    }
}
