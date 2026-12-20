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
        drawCloakFire(canvas);
        drawEmbers(canvas);
        drawRasengan(canvas);
        canvas.restore();
        postInvalidateDelayed(33L);
    }

    private void drawTails(Canvas canvas) {
        // Filled, curved ribbons taper to a point; focus bends their tips gently.
        // Five tails on the left and four on the right, with distinct tips.
        final float[] endX = {35f, 165f, 315f, 470f, 330f,
                1115f, 1320f, 1510f, 1655f};
        final float[] endY = {430f, 270f, 140f, 40f, 610f,
                55f, 165f, 330f, 520f};
        for (int i = 0; i < endX.length; i++) {
            boolean left = i < 5;
            float startX = left ? 765f : 920f;
            float startY = 555f + (left ? i : i - 5) * 29f;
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
                    c2x, c2y, tipX, tipY, 1.9f, i), chakraPaint);
            chakraPaint.setColor(0xb4f45809);
            canvas.drawPath(tailRibbon(startX, startY, c1x, c1y,
                    c2x, c2y, tipX, tipY, 1f, i), chakraPaint);
            chakraPaint.setColor(0xa6ffba48);
            canvas.drawPath(tailRibbon(startX, startY, c1x, c1y,
                    c2x, c2y, tipX, tipY, .42f, i), chakraPaint);
        }
    }

    private Path tailRibbon(float x0, float y0, float x1, float y1,
                            float x2, float y2, float x3, float y3, float size, int tail) {
        final int samples = 48;
        float[] leftX = new float[samples + 1], leftY = new float[samples + 1];
        float[] rightX = new float[samples + 1], rightY = new float[samples + 1];
        for (int step = 0; step <= samples; step++) {
            float t = step / (float) samples, u = 1f - t;
            float x = u*u*u*x0 + 3f*u*u*t*x1 + 3f*u*t*t*x2 + t*t*t*x3;
            float y = u*u*u*y0 + 3f*u*u*t*y1 + 3f*u*t*t*y2 + t*t*t*y3;
            float dx = 3f*u*u*(x1-x0) + 6f*u*t*(x2-x1) + 3f*t*t*(x3-x2);
            float dy = 3f*u*u*(y1-y0) + 6f*u*t*(y2-y1) + 3f*t*t*(y3-y2);
            float length = Math.max(1f, (float) Math.hypot(dx, dy));
            float width = size * (25f + 29f * (float) Math.sin(Math.PI * t))
                    * (float) Math.pow(1f - t, .74f);
            // Animated asymmetric tongues break the smooth ribbon silhouette.
            float flutter = (float) Math.sin(t * 13f + seconds * 2.2f + tail * 1.7f)
                    * (float) Math.sin(Math.PI * t) * 17f;
            x += -dy / length * flutter;
            y += dx / length * flutter;
            float leftFlame = Math.max(0f, (float) Math.sin(t * 19f - seconds * 2.2f + tail * 2.3f));
            float rightFlame = Math.max(0f, (float) Math.sin(t * 17f + seconds * 2.0f + tail * 1.4f));
            float edgeFade = (float) Math.sin(Math.PI * t);
            float leftWidth = width + size * leftFlame * leftFlame * 12f * edgeFade;
            float rightWidth = width + size * rightFlame * rightFlame * 11f * edgeFade;
            leftX[step] = x - dy / length * leftWidth;
            leftY[step] = y + dx / length * leftWidth;
            rightX[step] = x + dy / length * rightWidth;
            rightY[step] = y - dx / length * rightWidth;
        }
        Path ribbon = new Path();
        ribbon.moveTo(leftX[0], leftY[0]);
        for (int i = 1; i <= samples; i++) ribbon.lineTo(leftX[i], leftY[i]);
        for (int i = samples; i >= 0; i--) ribbon.lineTo(rightX[i], rightY[i]);
        ribbon.close();
        return ribbon;
    }

    private void drawCloakFire(Canvas canvas) {
        // Small tongues trace the cloak edges without covering Naruto's face or markings.
        final float[] edgeX = {652f, 635f, 666f, 690f, 705f, 715f,
                920f, 942f, 966f, 993f, 1020f, 1040f};
        final float[] edgeY = {345f, 410f, 470f, 525f, 600f, 685f,
                320f, 390f, 475f, 550f, 625f, 705f};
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
            chakraPaint.setStyle(Paint.Style.FILL);
            chakraPaint.setColor(0x9cff6508);
            canvas.drawPath(flame, chakraPaint);
        }
    }

    private void drawEmbers(Canvas canvas) {
        chakraPaint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 22; i++) {
            float phase = (seconds * (.31f + i % 4 * .04f) + i * .237f) % 1f;
            float side = i % 2 == 0 ? -1f : 1f;
            float x = 840f + side * (120f + i % 5 * 30f)
                    + (float) Math.sin(seconds * 1.2f + i * 2.4f) * 22f;
            float y = 735f - phase * 450f;
            float fade = Math.min(1f, Math.min(phase * 5f, (1f - phase) * 5f));
            chakraPaint.setColor(((int) (fade * 105f) << 24) | 0xffaa33);
            canvas.drawCircle(x, y, 2f + i % 3 * 1.4f, chakraPaint);
        }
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
