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
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Private fork effect: the Mangekyo patterns turn inside the wallpaper's original irises. */
public final class EyeTrackerView extends View {
    private Bitmap wallpaper;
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
    private ValueAnimator sensingAnimator;
    private float sensingProgress = 1f;
    private float sensingTargetX = 836f;
    private float sensingTargetY = 760f;
    private final Paint sensingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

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
        if (sensingAnimator != null) sensingAnimator.cancel();
        sensingAnimator = ValueAnimator.ofFloat(0f, 1f);
        sensingAnimator.setDuration(520L);
        sensingAnimator.addUpdateListener(a -> {
            sensingProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        sensingAnimator.start();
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
        canvas.drawBitmap(wallpaper, 0f, 0f, bitmapPaint);
        if (DesignCatalog.INOSUKE.equals(design.id)) {
            drawInosukeMotion(canvas);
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
        // The middle of the mask follows focus and stays there. A soft edge keeps the
        // still arms, swords and forest from exposing a rectangular moving patch.
        int layer = canvas.saveLayer(535f, 0f, 1200f, 620f, null);
        canvas.save();
        canvas.translate(gazeX * 14f, gazeY * 14f);
        canvas.rotate(-gazeX * 3.1f, 865f, 265f);
        canvas.drawBitmap(wallpaper, 0f, 0f, bitmapPaint);
        canvas.restore();
        sensingPaint.setStyle(Paint.Style.FILL);
        sensingPaint.setShader(new RadialGradient(865f, 265f, 315f,
                new int[]{0xffffffff, 0xffffffff, 0x00ffffff},
                new float[]{0f, 0.66f, 1f}, Shader.TileMode.CLAMP));
        sensingPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        canvas.drawRect(535f, 0f, 1200f, 620f, sensingPaint);
        sensingPaint.setXfermode(null);
        sensingPaint.setShader(null);
        canvas.restoreToCount(layer);

        // A persistent mist halo leans toward the focused item. Soft translucent
        // ellipses replace the old solid beam and rings.
        canvas.save();
        canvas.rotate(-gazeX * 7f, 860f, 460f);
        canvas.scale(1.16f, 0.67f, 860f, 460f);
        sensingPaint.setShader(new RadialGradient(860f + gazeX * 28f,
                460f + gazeY * 17f, 440f,
                new int[]{0x0038cfff, 0x0038cfff, 0x6938cfff, 0x0038cfff},
                new float[]{0f, 0.42f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(860f + gazeX * 28f, 460f + gazeY * 17f, 440f, sensingPaint);
        canvas.restore();

        float sx = 860f + gazeX * 25f;
        float sy = 485f + gazeY * 12f;
        float ex = sensingTargetX;
        float ey = sensingTargetY;
        float extent = 0.24f + 0.76f * sensingProgress;
        for (int i = 0; i < 6; i++) {
            float t = (i + 1f) / 7f * extent;
            float bend = (float) Math.sin(Math.PI * t) * (ey > sy ? -75f : 65f);
            float px = sx + (ex - sx) * t;
            float py = sy + (ey - sy) * t + bend;
            float radius = 114f - i * 6f;
            sensingPaint.setShader(new RadialGradient(px, py, radius,
                    new int[]{0x703bd8ff, 0x3e3bd8ff, 0x003bd8ff},
                    new float[]{0f, 0.40f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(px, py, radius, sensingPaint);
        }
        sensingPaint.setShader(null);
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
        if (sensingAnimator != null) sensingAnimator.cancel();
        super.onDetachedFromWindow();
    }
}
