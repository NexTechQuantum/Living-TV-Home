package com.gathin.tvhome;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** A short, allocation-light flock that leaves the ninja wallpaper before an app opens. */
final class CrowFlightView extends View {
    static final String MOTION_KEY = "ninja_crow_motion";
    static final String SOUND_KEY = "ninja_crow_sound";
    private static final float[] END_X = {-0.20f, 0.08f, 0.28f, 0.58f, 0.83f, 1.18f, -0.10f, 1.07f};
    private static final float[] END_Y = {0.06f, -0.20f, -0.26f, -0.19f, -0.13f, 0.10f, 0.74f, 0.73f};
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float progress;
    private ValueAnimator animator;

    CrowFlightView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setFocusable(false);
        body.setColor(0xF3080B17);
        edge.setColor(0xB4C0D4EA);
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(2.2f);
    }

    void play(Runnable finished) {
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(360L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean done;
            @Override public void onAnimationEnd(Animator animation) {
                if (!done) { done = true; finished.run(); }
            }
        });
        animator.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float fade = Math.min(1f, (1f - progress) * 2.2f);
        body.setAlpha(Math.round(243 * fade));
        edge.setAlpha(Math.round(150 * fade));
        for (int i = 0; i < END_X.length; i++) {
            float startX = (0.50f + (i % 3 - 1) * 0.018f) * w;
            float startY = (0.39f + (i % 4 - 1.5f) * 0.012f) * h;
            float x = startX + (END_X[i] * w - startX) * progress;
            float y = startY + (END_Y[i] * h - startY) * progress;
            float size = (23f + (i % 3) * 5f) * getResources().getDisplayMetrics().density
                    * (0.55f + progress * 0.65f);
            canvas.save();
            canvas.translate(x, y);
            if (END_X[i] < 0.5f) canvas.scale(-1f, 1f);
            Path bird = new Path();
            bird.moveTo(-size, -size * 0.48f);
            bird.quadTo(-size * 0.25f, -size * 0.16f, 0f, size * 0.08f);
            bird.quadTo(size * 0.32f, -size * 0.17f, size, -size * 0.47f);
            bird.quadTo(size * 0.55f, size * 0.11f, size * 0.09f, size * 0.25f);
            bird.lineTo(0f, size * 0.49f);
            bird.lineTo(-size * 0.10f, size * 0.25f);
            bird.quadTo(-size * 0.56f, size * 0.11f, -size, -size * 0.48f);
            bird.close();
            canvas.drawPath(bird, body);
            canvas.drawPath(bird, edge);
            canvas.drawOval(-size * 0.12f, -size * 0.06f,
                    size * 0.24f, size * 0.38f, body);
            canvas.drawCircle(size * 0.24f, size * 0.02f, size * 0.12f, body);
            Path beak = new Path();
            beak.moveTo(size * 0.32f, -size * 0.02f);
            beak.lineTo(size * 0.52f, size * 0.05f);
            beak.lineTo(size * 0.32f, size * 0.09f);
            beak.close();
            canvas.drawPath(beak, body);
            canvas.restore();
        }
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }
}
