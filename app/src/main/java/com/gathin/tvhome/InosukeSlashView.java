package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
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
        animation.setDuration(510L);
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
        float reveal = Math.min(1f, progress * 2.4f);
        float fade = Math.min(1f, (1f - progress) * 2.2f);
        int alpha = (int) (fade * 230f);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        for (int pass = 0; pass < 2; pass++) {
            stroke.setStrokeWidth(pass == 0 ? 13f : 3.5f);
            stroke.setColor(((pass == 0 ? alpha / 3 : alpha) << 24)
                    | (pass == 0 ? 0x208cff : 0xb9f9ff));
            canvas.drawLine(w * .15f, h * .18f,
                    w * (.15f + .70f * reveal), h * (.18f + .64f * reveal), stroke);
            if (progress > .13f) {
                float second = Math.min(1f, (progress - .13f) * 2.8f);
                canvas.drawLine(w * .85f, h * .18f,
                        w * (.85f - .70f * second), h * (.18f + .64f * second), stroke);
            }
        }
    }
}
