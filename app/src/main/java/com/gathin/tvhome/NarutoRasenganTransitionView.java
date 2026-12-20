package com.gathin.tvhome;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Rasengan grows in Naruto's hand, then arcs toward the selected app. */
final class NarutoRasenganTransitionView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float progress;
    private final float destinationX;
    private final float destinationY;

    NarutoRasenganTransitionView(Context context, float destinationX, float destinationY) {
        super(context);
        this.destinationX = destinationX;
        this.destinationY = destinationY;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void play(Runnable finished) {
        ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(860L);
        animation.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) { finished.run(); }
        });
        animation.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        if (w == 0f || h == 0f) return;
        float startX = w * 523f / 1672f;
        float startY = h * 325f / 941f;
        float travel = Math.max(0f, Math.min(1f, (progress - .27f) / .57f));
        travel = travel * travel * (3f - 2f * travel);
        float x = startX + (destinationX - startX) * travel;
        float y = startY + (destinationY - startY) * travel
                - (float) Math.sin(Math.PI * travel) * h * .13f;
        float size = Math.min(w, h) * (.034f + .034f * Math.min(1f, progress * 3f));
        float fade = Math.min(1f, (1f - progress) * 5f);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(((int) (fade * 78f) << 24) | 0x298cff);
        canvas.drawCircle(x, y, size * 1.8f, paint);
        paint.setColor(((int) (fade * 210f) << 24) | 0x7edfff);
        canvas.drawCircle(x, y, size, paint);
        paint.setColor(((int) (fade * 235f) << 24) | 0xe7ffff);
        canvas.drawCircle(x, y, size * .27f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, w * .002f));
        for (int i = 0; i < 4; i++) {
            float radius = size * (.64f + i * .12f);
            paint.setColor(((int) (fade * 195f) << 24) | 0xf0ffff);
            canvas.drawArc(new RectF(x - radius, y - radius * .75f,
                    x + radius, y + radius * .75f), progress * 540f + i * 90f,
                    95f, false, paint);
        }
        if (progress > .76f) {
            float impact = (progress - .76f) / .24f;
            paint.setStrokeWidth(w * .006f * (1f - impact));
            paint.setColor(((int) ((1f - impact) * 230f) << 24) | 0xd8ffff);
            canvas.drawCircle(destinationX, destinationY, size * (1f + impact * 3f), paint);
        }
    }
}
