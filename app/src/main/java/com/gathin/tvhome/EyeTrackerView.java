package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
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
    private float gazeX;
    private float gazeY = 0.35f;
    private ValueAnimator animator;

    public EyeTrackerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void setPreviewDesign(String id) {
        previewDesign = id;
        invalidate();
    }

    void trackDockPosition(int position, int columns) {
        if (position < 0 || position >= columns || columns < 2) return;
        track(position * 2f / (columns - 1f) - 1f, 0.35f);
    }

    void trackTopPosition(int position) {
        track(0.35f + Math.max(0, Math.min(2, position)) * 0.32f, -0.8f);
    }

    private void track(float x, float y) {
        float fromX = gazeX, fromY = gazeY;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(260L);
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
        if (design.ninjaEyes) {
            if (DesignCatalog.NINJA_CLASSIC.equals(design.id)) {
                drawEye(canvas, 581f, 370f, 23f, 20f, false);
                drawEye(canvas, 887f, 326f, 32f, -12f, false);
            } else {
                drawEye(canvas, 581f, 370f, 23f, 20f, true);
                drawEye(canvas, 887f, 326f, 32f, -12f, true);
            }
            drawRightHair(canvas);
        }
        canvas.restore();
    }

    /** Put the wallpaper's original foreground strands back over the right iris. */
    private void drawRightHair(Canvas canvas) {
        canvas.save();
        Path hair = new Path();
        // Fringe over the upper edge of the eye.
        hair.moveTo(850f, 285f);
        hair.lineTo(950f, 285f);
        hair.lineTo(950f, 307f);
        hair.lineTo(927f, 309f);
        hair.lineTo(903f, 312f);
        hair.lineTo(881f, 319f);
        hair.lineTo(850f, 332f);
        hair.close();
        // Two narrow strands that cross the eye below the fringe.
        hair.moveTo(861f, 285f);
        hair.lineTo(874f, 285f);
        hair.lineTo(875f, 332f);
        hair.lineTo(882f, 375f);
        hair.lineTo(870f, 375f);
        hair.lineTo(866f, 335f);
        hair.close();
        hair.moveTo(833f, 285f);
        hair.lineTo(843f, 285f);
        hair.lineTo(846f, 379f);
        hair.lineTo(838f, 379f);
        hair.close();
        // The broad centre strand is the most visible one across the pupil.
        hair.moveTo(865f, 285f);
        hair.lineTo(881f, 285f);
        hair.lineTo(881f, 380f);
        hair.lineTo(868f, 380f);
        hair.close();
        hair.moveTo(925f, 285f);
        hair.lineTo(934f, 285f);
        hair.lineTo(936f, 348f);
        hair.lineTo(942f, 375f);
        hair.lineTo(931f, 375f);
        hair.lineTo(927f, 349f);
        hair.close();
        canvas.clipPath(hair);
        canvas.drawBitmap(wallpaper, 0f, 0f, bitmapPaint);
        canvas.restore();
    }

    /** Both designs share the original iris placement, eye mask and gaze offset. */
    private void drawEye(Canvas canvas, float cx, float cy, float radius, float tilt,
                         boolean mangekyo) {
        canvas.save();
        // Traced from the owner's marked screenshot. The upper edge follows the eyelid;
        // the coloured iris cannot paint over the lid or the white of the eye.
        Path opening = new Path();
        if (cx < 700f) {
            opening.moveTo(556f, 350f);
            opening.cubicTo(571f, 348f, 592f, 352f, 601f, 365f);
            opening.cubicTo(607f, 380f, 595f, 392f, 581f, 393f);
            opening.cubicTo(564f, 393f, 555f, 381f, 556f, 350f);
        } else {
            opening.moveTo(855f, 313f);
            opening.cubicTo(873f, 307f, 897f, 305f, 910f, 309f);
            opening.cubicTo(923f, 316f, 923f, 334f, 908f, 348f);
            opening.cubicTo(894f, 359f, 870f, 356f, 859f, 341f);
            opening.cubicTo(855f, 333f, 854f, 323f, 855f, 313f);
        }
        opening.close();
        canvas.clipPath(opening);
        // The source irises follow the slanted eyelids, rather than facing the screen flat.
        canvas.rotate(tilt, cx, cy);
        canvas.scale(1f, 0.82f, cx, cy);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        // Keep the entire moving symbol within the iris even at either end of the dock.
        float px = cx + gazeX * 4f;
        float py = cy + gazeY * 2.5f;
        float fillRadius = cx < 700f ? 34f : 43f;
        paint.setShader(new RadialGradient(cx, cy, fillRadius,
                new int[]{0xEEDF281C, 0xDDB9090A, 0xAA4F0208},
                new float[]{0f, 0.50f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, fillRadius, paint);
        paint.setShader(null);
        paint.setColor(0xFF250308);
        paint.setStyle(Paint.Style.FILL);
        Path iris = new Path();
        iris.addCircle(cx, cy, radius * 0.88f, Path.Direction.CW);
        canvas.clipPath(iris);
        if (mangekyo) {
            drawMangekyoPattern(canvas, px, py, radius);
            canvas.restore();
            return;
        }
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(px, py, radius * 0.55f, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(px, py, radius * 0.17f, paint);
        for (int i = 0; i < 3; i++) {
            float angle = (float) (i * 2 * Math.PI / 3 - Math.PI / 2);
            float tx = px + (float) Math.cos(angle) * radius * 0.53f;
            float ty = py + (float) Math.sin(angle) * radius * 0.53f;
            canvas.drawCircle(tx, ty, radius * 0.12f, paint);
            Path tail = new Path();
            tail.moveTo(tx - radius * 0.10f, ty - radius * 0.03f);
            tail.quadTo(tx + radius * 0.08f, ty - radius * 0.17f,
                    tx + radius * 0.17f, ty - radius * 0.11f);
            tail.quadTo(tx + radius * 0.05f, ty + radius * 0.03f,
                    tx - radius * 0.10f, ty - radius * 0.03f);
            canvas.save();
            canvas.rotate((float) Math.toDegrees(angle) + 90f, tx, ty);
            canvas.drawPath(tail, paint);
            canvas.restore();
        }
        canvas.restore();
    }

    /** Only the dark symbol moves and turns; the red iris stays attached to the painted eye. */
    private void drawMangekyoPattern(Canvas canvas, float px, float py, float irisRadius) {
        canvas.save();
        canvas.translate(px, py);
        canvas.rotate(gazeX * 40f + gazeY * 7f);
        float r = irisRadius * 0.65f;
        paint.setShader(null);
        paint.setColor(0xFF1E050A);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.rotate(i * 120f);
            Path blade = new Path();
            blade.moveTo(-r * 0.21f, -r * 0.09f);
            blade.cubicTo(-r * 0.29f, -r * 0.58f, -r * 0.06f, -r * 0.88f,
                    r * 0.47f, -r * 1.02f);
            blade.cubicTo(r * 0.11f, -r * 0.83f, r * 0.06f, -r * 0.57f,
                    r * 0.28f, -r * 0.15f);
            blade.cubicTo(r * 0.04f, -r * 0.09f, -r * 0.10f, -r * 0.02f,
                    -r * 0.21f, -r * 0.09f);
            blade.close();
            canvas.drawPath(blade, paint);
            canvas.restore();
        }
        paint.setColor(0xFFE3251B);
        canvas.drawCircle(0f, 0f, r * 0.16f, paint);
        canvas.restore();
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }
}
