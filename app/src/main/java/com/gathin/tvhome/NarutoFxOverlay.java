package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/** Small foreground accents retained from the original Naruto Canvas theme. */
final class NarutoFxOverlay extends View {
    private static final float WIDTH = 1672f, HEIGHT = 941f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean active;
    private float seconds;
    private long lastFrame;

    NarutoFxOverlay(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setFocusable(false);
    }

    void setActive(boolean value) {
        active = value;
        lastFrame = 0L;
        if (value) invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (!active || getWidth() == 0 || getHeight() == 0) return;
        long now = SystemClock.uptimeMillis();
        float dt = lastFrame == 0L ? 0f : Math.min(.06f, (now - lastFrame) / 1000f);
        lastFrame = now;
        seconds += dt;
        float scale = Math.max(getWidth() / WIDTH, getHeight() / HEIGHT);
        canvas.save();
        canvas.translate((getWidth() - WIDTH * scale) / 2f,
                (getHeight() - HEIGHT * scale) / 2f);
        canvas.scale(scale, scale);
        drawCloakFire(canvas);
        drawRasengan(canvas);
        canvas.restore();
        postInvalidateDelayed(33L);
    }

    private void drawCloakFire(Canvas canvas) {
        final float[] edgeX = {652f, 635f, 666f, 690f, 705f, 715f,
                920f, 942f, 966f, 993f, 1020f, 1040f};
        final float[] edgeY = {345f, 410f, 470f, 525f, 600f, 685f,
                320f, 390f, 475f, 550f, 625f, 705f};
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x9cff6508);
        for (int i = 0; i < edgeX.length; i++) {
            float side = i < 6 ? -1f : 1f;
            float flicker = (float) Math.sin(seconds * (3.4f + i * .13f) + i * 2.1f);
            float height = 29f + i % 3 * 10f + flicker * 7f;
            float x = edgeX[i], y = edgeY[i];
            Path flame = new Path();
            flame.moveTo(x, y + 22f);
            flame.cubicTo(x + side * 24f, y - 5f,
                    x + side * 27f, y - height * .35f,
                    x + side * (26f + flicker * 7f), y - height);
            flame.cubicTo(x + side * 14f, y - height * .48f,
                    x + side * 12f, y + 4f, x, y + 22f);
            flame.close();
            canvas.drawPath(flame, paint);
        }
    }

    private void drawRasengan(Canvas canvas) {
        float cx = 523f, cy = 325f;
        float pulse = (float) Math.sin(seconds * 3.2f);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x2545baff);
        canvas.drawCircle(cx, cy, 104f + pulse * 8f, paint);
        paint.setColor(0x50c8faff);
        canvas.drawCircle(cx, cy, 36f + pulse * 5f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 5; i++) {
            float radius = 46f + i * 9f + pulse * 4f;
            float phase = seconds * (75f + i * 19f) + i * 72f;
            paint.setStrokeWidth(i % 2 == 0 ? 2.5f : 4f);
            paint.setColor(i % 2 == 0 ? 0x9eeaffff : 0x985dcaff);
            canvas.drawArc(new RectF(cx - radius, cy - radius * .7f,
                    cx + radius, cy + radius * .7f), phase, 110f, false, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }
}
