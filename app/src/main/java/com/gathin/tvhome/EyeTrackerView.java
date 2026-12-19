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
                drawClassicEye(canvas, 591f, 368f, 31f, 23f, 25f);
                drawClassicEye(canvas, 894f, 337f, 55f, 28f, 31f);
            } else {
                drawEye(canvas, 590f + gazeX * 5.5f, 367f + gazeY * 2f, 27f, 19f, 20f);
                drawEye(canvas, 889f + gazeX * 7f, 329f + gazeY * 2.5f, 32f, 22f, -12f);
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

    /** Original Sharingan artwork and tracking, retained as its own gallery design. */
    private void drawClassicEye(Canvas canvas, float cx, float cy,
                                float apertureX, float apertureY, float radius) {
        canvas.save();
        Path aperture = new Path();
        aperture.addOval(cx - apertureX, cy - apertureY, cx + apertureX,
                cy + apertureY, Path.Direction.CW);
        canvas.clipPath(aperture);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        float px = cx + gazeX * 5.5f;
        float py = cy + gazeY * 3.5f;
        paint.setShader(new RadialGradient(cx, cy, radius,
                new int[]{0xFFDF281C, 0xFFB9090A, 0xFF4F0208},
                new float[]{0f, 0.68f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setShader(null);
        paint.setColor(0xFF250308);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f);
        canvas.drawCircle(cx, cy, radius * 0.90f, paint);
        paint.setStyle(Paint.Style.FILL);
        Path iris = new Path();
        iris.addCircle(cx, cy, radius * 0.88f, Path.Direction.CW);
        canvas.clipPath(iris);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(px, py, radius * 0.68f, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(px, py, radius * 0.20f, paint);
        for (int i = 0; i < 3; i++) {
            float angle = (float) (i * 2 * Math.PI / 3 - Math.PI / 2);
            float tx = px + (float) Math.cos(angle) * radius * 0.66f;
            float ty = py + (float) Math.sin(angle) * radius * 0.66f;
            canvas.drawCircle(tx, ty, radius * 0.15f, paint);
            Path tail = new Path();
            tail.moveTo(tx - radius * 0.13f, ty - radius * 0.04f);
            tail.quadTo(tx + radius * 0.10f, ty - radius * 0.23f,
                    tx + radius * 0.25f, ty - radius * 0.14f);
            tail.quadTo(tx + radius * 0.06f, ty + radius * 0.04f,
                    tx - radius * 0.13f, ty - radius * 0.04f);
            canvas.save();
            canvas.rotate((float) Math.toDegrees(angle) + 90f, tx, ty);
            canvas.drawPath(tail, paint);
            canvas.restore();
        }
        canvas.restore();
    }

    private void drawEye(Canvas canvas, float cx, float cy, float radiusX, float radiusY, float tilt) {
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(tilt);
        // The narrow axis follows the angle of the painted eye, while its centre never leaves the iris.
        canvas.scale(radiusX / 26f, radiusY / 26f);
        Path iris = new Path();
        iris.addCircle(0f, 0f, 26f, Path.Direction.CW);
        canvas.clipPath(iris);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(-5f, -6f, 31f,
                new int[]{0xFFE82625, 0xFFB70E19, 0xFF35070E},
                new float[]{0f, 0.60f, 1f}, Shader.TileMode.CLAMP));
        paint.setAlpha(238);
        canvas.drawCircle(0f, 0f, 26f, paint);
        paint.setShader(null);
        paint.setAlpha(255);
        paint.setColor(0xFF1E050A);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.6f);
        canvas.drawCircle(0f, 0f, 24.7f, paint);
        paint.setStyle(Paint.Style.FILL);
        // Focus rotates the pinwheel within a fixed, perspective-shaped iris.
        canvas.rotate(gazeX * 42f + gazeY * 7f);
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.rotate(i * 120f);
            Path blade = new Path();
            blade.moveTo(-3.9f, -3.1f);
            blade.cubicTo(-1.0f, -14.6f, 3.4f, -20.3f, 10.7f, -23.7f);
            blade.cubicTo(4.4f, -22.4f, 2.1f, -14.0f, 4.2f, -4.9f);
            blade.close();
            canvas.drawPath(blade, paint);
            canvas.restore();
        }
        paint.setColor(0xFFE52624);
        canvas.drawCircle(0f, 0f, 3.2f, paint);
        canvas.restore();
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }
}
