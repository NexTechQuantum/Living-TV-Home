package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Private fork effect: two Sharingan irises follow the focused control. */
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
            drawEye(canvas, 591f, 367f, 31f, 23f, 25f);
            drawEye(canvas, 890f, 329f, 54f, 29f, 30f);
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

    private void drawEye(Canvas canvas, float cx, float cy, float apertureX, float apertureY, float radius) {
        canvas.save();
        Path aperture = new Path();
        aperture.addOval(cx - apertureX, cy - apertureY, cx + apertureX,
                cy + apertureY, Path.Direction.CW);
        canvas.clipPath(aperture);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        float px = cx + gazeX * 4.5f;
        float py = cy + gazeY * 2.5f;
        paint.setShader(new RadialGradient(px, py, radius,
                new int[]{0xFFF7251A, 0xFFD00510, 0xFF74000B},
                new float[]{0f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(px, py, radius, paint);
        paint.setShader(null);
        paint.setColor(0xFF160006);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.2f);
        canvas.drawCircle(px, py, radius * 0.93f, paint);
        paint.setStyle(Paint.Style.FILL);
        Path iris = new Path();
        iris.addCircle(px, py, radius * 0.92f, Path.Direction.CW);
        canvas.clipPath(iris);
        // Itachi's Mangekyo is a three-bladed pinwheel, unlike the small tomoe in a normal Sharingan.
        for (int i = 0; i < 3; i++) {
            canvas.save();
            canvas.rotate(i * 120f, px, py);
            Path blade = new Path();
            blade.moveTo(px - radius * 0.15f, py - radius * 0.12f);
            blade.cubicTo(px - radius * 0.04f, py - radius * 0.56f,
                    px + radius * 0.13f, py - radius * 0.78f,
                    px + radius * 0.41f, py - radius * 0.91f);
            blade.cubicTo(px + radius * 0.17f, py - radius * 0.86f,
                    px + radius * 0.08f, py - radius * 0.54f,
                    px + radius * 0.16f, py - radius * 0.19f);
            blade.close();
            canvas.drawPath(blade, paint);
            canvas.restore();
        }
        paint.setColor(0xFFF3261C);
        canvas.drawCircle(px, py, radius * 0.12f, paint);
        canvas.restore();
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }
}
