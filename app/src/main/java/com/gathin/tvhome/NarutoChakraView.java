package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

/** Village, procedural Kurama tails, character, and a forming Rasengan. */
public final class NarutoChakraView extends View {
    private static final float WIDTH = 1672f;
    private static final float HEIGHT = 941f;
    private final Paint imagePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint chakraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Bitmap village;
    private Bitmap character;
    private boolean active;
    private float focusX = 0f;
    private float tailLean;
    private float seconds;
    private long lastFrame;

    public NarutoChakraView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void setActive(boolean value) {
        active = value;
        lastFrame = 0L;
        if (value) invalidate();
    }

    void trackDockPosition(int position, int columns) {
        if (columns > 1) setFocus((position + .5f) * 2f / columns - 1f);
    }

    void trackScreenX(float screenX) {
        if (getWidth() > 0) setFocus((screenX / getWidth() - .5f) * 2f);
    }

    private void setFocus(float value) {
        focusX = Math.max(-1f, Math.min(1f, value));
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (!active || getWidth() == 0 || getHeight() == 0) return;
        if (village == null) {
            village = BitmapFactory.decodeResource(getResources(), R.drawable.naruto_village);
            character = BitmapFactory.decodeResource(getResources(), R.drawable.naruto_character);
        }
        long now = SystemClock.uptimeMillis();
        float dt = lastFrame == 0L ? 0f : Math.min(.06f, (now - lastFrame) / 1000f);
        lastFrame = now;
        seconds += dt;
        tailLean += (focusX - tailLean) * Math.min(1f, dt * 2.4f);
        float scale = Math.max(getWidth() / WIDTH, getHeight() / HEIGHT);
        canvas.save();
        canvas.translate((getWidth() - WIDTH * scale) / 2f,
                (getHeight() - HEIGHT * scale) / 2f);
        canvas.scale(scale, scale);
        canvas.drawBitmap(village, 0f, 0f, imagePaint);
        drawTails(canvas);
        canvas.drawBitmap(character, null, new RectF(0f, 0f, WIDTH, HEIGHT), imagePaint);
        drawRasengan(canvas);
        canvas.restore();
        postInvalidateDelayed(33L);
    }

    private void drawTails(Canvas canvas) {
        // Filled, curved ribbons taper to a point; focus bends their tips gently.
        final float[] endX = {42f, 245f, 470f, 545f, 1120f, 1410f, 1610f};
        final float[] endY = {320f, 155f, 55f, 400f, 85f, 205f, 440f};
        for (int i = 0; i < endX.length; i++) {
            boolean left = i < 4;
            float startX = left ? 765f : 920f;
            float startY = 585f + (i % 3) * 25f;
            float wave = (float) Math.sin(seconds * (1.2f + i * .09f) + i * 1.7f);
            float tipX = endX[i] + tailLean * 105f + wave * 30f;
            float tipY = endY[i] + (float) Math.sin(seconds * .8f + i) * 22f;
            float turn = left ? -1f : 1f;
            float c1x = startX + turn * (130f + i * 12f);
            float c1y = startY - 185f + wave * 25f;
            float c2x = tipX - turn * (140f + i * 7f);
            float c2y = tipY + 120f + wave * 40f;
            chakraPaint.setStyle(Paint.Style.FILL);
            chakraPaint.setColor(0x428e2b00);
            canvas.drawPath(tailRibbon(startX, startY, c1x, c1y,
                    c2x, c2y, tipX, tipY, 1.9f), chakraPaint);
            chakraPaint.setColor(0xb4f45809);
            canvas.drawPath(tailRibbon(startX, startY, c1x, c1y,
                    c2x, c2y, tipX, tipY, 1f), chakraPaint);
            chakraPaint.setColor(0xa6ffba48);
            canvas.drawPath(tailRibbon(startX, startY, c1x, c1y,
                    c2x, c2y, tipX, tipY, .42f), chakraPaint);
        }
    }

    private Path tailRibbon(float x0, float y0, float x1, float y1,
                            float x2, float y2, float x3, float y3, float size) {
        final int samples = 22;
        float[] leftX = new float[samples + 1], leftY = new float[samples + 1];
        float[] rightX = new float[samples + 1], rightY = new float[samples + 1];
        for (int step = 0; step <= samples; step++) {
            float t = step / (float) samples, u = 1f - t;
            float x = u*u*u*x0 + 3f*u*u*t*x1 + 3f*u*t*t*x2 + t*t*t*x3;
            float y = u*u*u*y0 + 3f*u*u*t*y1 + 3f*u*t*t*y2 + t*t*t*y3;
            float dx = 3f*u*u*(x1-x0) + 6f*u*t*(x2-x1) + 3f*t*t*(x3-x2);
            float dy = 3f*u*u*(y1-y0) + 6f*u*t*(y2-y1) + 3f*t*t*(y3-y2);
            float length = Math.max(1f, (float) Math.hypot(dx, dy));
            float width = size * (28f + 32f * (float) Math.sin(Math.PI * t))
                    * (float) Math.pow(1f - t, .74f);
            float nx = -dy / length * width, ny = dx / length * width;
            leftX[step] = x + nx; leftY[step] = y + ny;
            rightX[step] = x - nx; rightY[step] = y - ny;
        }
        Path ribbon = new Path();
        ribbon.moveTo(leftX[0], leftY[0]);
        for (int i = 1; i <= samples; i++) ribbon.lineTo(leftX[i], leftY[i]);
        for (int i = samples; i >= 0; i--) ribbon.lineTo(rightX[i], rightY[i]);
        ribbon.close();
        return ribbon;
    }

    private void drawRasengan(Canvas canvas) {
        float cx = 523f, cy = 325f;
        float pulse = (float) Math.sin(seconds * 3.2f);
        chakraPaint.setStyle(Paint.Style.FILL);
        chakraPaint.setColor(0x2545baff);
        canvas.drawCircle(cx, cy, 104f + pulse * 8f, chakraPaint);
        chakraPaint.setColor(0x50c8faff);
        canvas.drawCircle(cx, cy, 36f + pulse * 5f, chakraPaint);
        chakraPaint.setStyle(Paint.Style.STROKE);
        chakraPaint.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 5; i++) {
            float radius = 46f + i * 9f + pulse * 4f;
            float phase = seconds * (75f + i * 19f) + i * 72f;
            chakraPaint.setStrokeWidth(i % 2 == 0 ? 2.5f : 4f);
            chakraPaint.setColor(i % 2 == 0 ? 0x9eeaffff : 0x985dcaff);
            canvas.drawArc(new RectF(cx - radius, cy - radius * .7f,
                    cx + radius, cy + radius * .7f), phase, 110f, false, chakraPaint);
        }
        chakraPaint.setStyle(Paint.Style.FILL);
    }

    @Override protected void onDetachedFromWindow() {
        active = false;
        lastFrame = 0L;
        super.onDetachedFromWindow();
    }
}
