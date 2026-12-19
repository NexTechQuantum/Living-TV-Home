package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Brief crossed sword trails shown between OK and launching the selected app. */
final class InosukeSlashView extends View {
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float progress;

    InosukeSlashView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void play(Runnable finished) {
        ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(650L);
        animation.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animation.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator a) { finished.run(); }
        });
        animation.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (w == 0f || h == 0f) return;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        // The grips in the wallpaper sit near 37% and 63% of the screen width,
        // just above the dock. Each blade sweeps across from its own grip.
        drawBlade(canvas, w * .37f, h * .71f, w * .93f, h * .16f,
                Math.min(1f, progress * 1.65f));
        if (progress > .13f) {
            drawBlade(canvas, w * .63f, h * .71f, w * .07f, h * .16f,
                    Math.min(1f, (progress - .13f) * 1.95f));
        }
        float flash = Math.max(0f, 1f - Math.abs(progress - .50f) * 6f);
        if (flash > 0f) {
            stroke.setStyle(Paint.Style.FILL);
            stroke.setColor(((int) (flash * 95f) << 24) | 0xb5f5ff);
            canvas.drawCircle(w * .5f, h * .43f, 26f * flash, stroke);
        }
    }

    private void drawBlade(Canvas canvas, float sx, float sy, float ex, float ey, float t) {
        if (t <= 0f) return;
        float from = Math.max(0f, t - .31f);
        Path sweep = new Path();
        for (int i = 0; i <= 12; i++) {
            float p = from + (t - from) * i / 12f;
            float x = sx + (ex - sx) * p;
            float y = sy + (ey - sy) * p - (float) Math.sin(Math.PI * p) * 65f;
            if (i == 0) sweep.moveTo(x, y); else sweep.lineTo(x, y);
        }
        float fade = Math.min(1f, (1f - t) * 3f);
        int alpha = (int) (fade * 255f);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(38f);
        stroke.setColor(((alpha / 8) << 24) | 0x178cff);
        canvas.drawPath(sweep, stroke);
        stroke.setStrokeWidth(15f);
        stroke.setColor(((alpha / 3) << 24) | 0x4abaff);
        canvas.drawPath(sweep, stroke);
        stroke.setStrokeWidth(3.2f);
        stroke.setColor((alpha << 24) | 0xe9ffff);
        canvas.drawPath(sweep, stroke);
    }
}
