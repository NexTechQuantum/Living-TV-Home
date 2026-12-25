package com.gathin.tvhome;

// Storm artwork and rendering adapted from xxxpanixxx84-pixel/Android-TV-Launcher,
// original layered scene: commit a140750407b3ebc17a308c0974fd608c8d71a45e.
// Rain curtains and splash approach informed by the later 3.8.4 release;
// geometry and effects below are adapted for our existing 1280x720 artwork.

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;

import java.util.List;

/**
 * Animated Assassin's Creed storm wallpaper with a brief bolt on OK
 * ("Wetterleuchten über den Wolken", v3.7.7). Draw order matches the approved preview:
 *   1. Base wallpaper (storm_city_wallpaper.jpg, original brightness), center-cropped for any TV
 *      resolution/aspect ratio.
 *   2. Localized fiery-crimson cloud patches and one short lightning bolt on OK.
 *   3. Gothic skyline occlusion (storm_skyline_fg.webp) so dome & spires stay crisply in front.
 *   4. Drifting rain sheets plus batched distant and city rain.
 *   5. Hooded Assassin + stone parapet cutout (storm_assassin_fg.webp) in front of the city rain.
 *   6. Soft foreground rain and small impact splashes on the suit and parapet.
 */
public final class StormLightningView extends View {
    private static final long FRAME_INTERVAL_MS = 28L; // ~35 fps: smooth and light on TV GPUs

    private static final int[] CLOUD_FALLOFF_COLORS = {
            0xFFFFFFFF,
            0xD8FFFFFF,
            0x78FFFFFF,
            0x1EFFFFFF,
            0x00FFFFFF,
    };
    private static final float[] CLOUD_FALLOFF_STOPS = {
            0.0f, 0.28f, 0.58f, 0.82f, 1.0f,
    };
    /** Peak paint alpha of a full-strength cloud patch (matches the approved preview). */
    private static final float CLOUD_PEAK_ALPHA = 242f;

    private final StormLightningEngine engine = new StormLightningEngine();
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint cloudGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint rainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix wallpaperMatrix = new Matrix();
    private final Matrix radialMatrix = new Matrix();
    private final float[] rainFarLines = new float[StormLightningEngine.RAIN_FAR_COUNT * 4];
    private final float[] rainMidLines = new float[StormLightningEngine.RAIN_MID_COUNT * 4];
    private final float[] rainFgLines = new float[StormLightningEngine.RAIN_FG_COUNT * 4];
    private final float[] splashPoint = new float[2];
    private final float density;

    private Bitmap wallpaper;
    private Bitmap cloudGlowBitmap;
    private BitmapShader cloudBitmapShader;
    private Bitmap skylineFgBitmap;
    private Bitmap assassinFgBitmap;
    private boolean assetsLoaded;

    private int lastLayoutW;
    private int lastLayoutH;

    private boolean active;
    private boolean loopScheduled;
    private long lastFrameMs;
    private float targetWind = StormLightningEngine.RAIN_SLANT;
    private float wind = StormLightningEngine.RAIN_SLANT;

    private final Runnable frameTick = new Runnable() {
        @Override
        public void run() {
            loopScheduled = false;
            if (!shouldAnimate()) return;
            invalidate();
            scheduleNextFrame();
        }
    };

    public StormLightningView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        rainPaint.setStyle(Paint.Style.STROKE);
        rainPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    /** Keys that represent remote navigation / interaction and should summon sheet lightning. */
    static boolean isTriggerKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_MENU:
            case KeyEvent.KEYCODE_CHANNEL_UP:
            case KeyEvent.KEYCODE_CHANNEL_DOWN:
            case KeyEvent.KEYCODE_PAGE_UP:
            case KeyEvent.KEYCODE_PAGE_DOWN:
            case KeyEvent.KEYCODE_TAB:
            case KeyEvent.KEYCODE_SPACE:
                return true;
            default:
                return false;
        }
    }

    /** Called by MainActivity onResume/onPause and when switching backgrounds. */
    void setActive(boolean active) {
        if (this.active == active) {
            if (active && shouldAnimate()) ensureLoopRunning();
            return;
        }
        this.active = active;
        if (active) {
            lastFrameMs = SystemClock.uptimeMillis();
            if (shouldAnimate()) {
                invalidate();
                ensureLoopRunning();
            }
        } else {
            stopLoop();
            engine.clearFlashes();
        }
    }

    /** Summon one random red sheet-lightning event (subject to engine cooldown). */
    void triggerLightning() {
        if (!shouldAnimate()) return;
        long now = SystemClock.uptimeMillis();
        if (engine.triggerFlash(now)) {
            invalidate();
            ensureLoopRunning();
        }
    }

    void trackDockPosition(int position, int columns) {
        if (columns < 2 || position < 0 || position >= columns) return;
        setFocusDirection(position * 2f / (columns - 1f) - 1f);
    }

    void trackTopPosition(int position) {
        setFocusDirection(0.35f + Math.max(0, Math.min(2, position)) * 0.32f);
    }

    void trackScreenX(float x) {
        if (getWidth() > 0) setFocusDirection(x * 2f / getWidth() - 1f);
    }

    private void setFocusDirection(float direction) {
        targetWind = Math.max(-1f, Math.min(1f, direction)) * 0.48f;
    }

    private boolean shouldAnimate() {
        return active && isAttachedToWindow()
                && getVisibility() == VISIBLE
                && getWindowVisibility() == VISIBLE;
    }

    private void ensureLoopRunning() {
        if (!loopScheduled && shouldAnimate()) {
            scheduleNextFrame();
        }
    }

    private void scheduleNextFrame() {
        loopScheduled = true;
        postOnAnimationDelayed(frameTick, FRAME_INTERVAL_MS);
    }

    private void stopLoop() {
        if (loopScheduled) {
            removeCallbacks(frameTick);
            loopScheduled = false;
        }
    }

    private void ensureAssets() {
        if (assetsLoaded) return;
        assetsLoaded = true;

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inScaled = false;

        wallpaper = BitmapFactory.decodeResource(getResources(), R.drawable.storm_city_wallpaper, opts);
        cloudGlowBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.storm_clouds_red_glow, opts);
        if (cloudGlowBitmap != null) {
            cloudBitmapShader = new BitmapShader(
                    cloudGlowBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        }
        skylineFgBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.storm_skyline_fg, opts);
        assassinFgBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.storm_assassin_fg, opts);
        lastLayoutW = 0; // force cover matrix sync
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility == VISIBLE && shouldAnimate()) {
            lastFrameMs = SystemClock.uptimeMillis();
            invalidate();
            ensureLoopRunning();
        } else {
            stopLoop();
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE && shouldAnimate()) {
            lastFrameMs = SystemClock.uptimeMillis();
            invalidate();
            ensureLoopRunning();
        } else {
            stopLoop();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (shouldAnimate()) {
            lastFrameMs = SystemClock.uptimeMillis();
            ensureLoopRunning();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopLoop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        ensureAssets();
        updateCoverMatrices(w, h);

        // Layer 1: Base wallpaper
        if (wallpaper != null) {
            canvas.drawBitmap(wallpaper, wallpaperMatrix, bitmapPaint);
        } else {
            canvas.drawColor(0xFF0A0D12);
        }

        long now = SystemClock.uptimeMillis();
        if (active) {
            float dt = lastFrameMs > 0L ? (now - lastFrameMs) / 1000f : 0.028f;
            lastFrameMs = now;
            wind += (targetWind - wind) * Math.min(1f, dt * 3.2f);
            engine.advanceRain(dt, wind);
        }
        engine.pruneFlashes(now);

        List<StormLightningEngine.FlashEvent> events = engine.activeEvents();
        if (!events.isEmpty()) {
            // Layer 2: Localized fiery-crimson sheet lightning shining through the cloud deck
            drawCloudFlashes(canvas, w, h, events, now);
            drawOkLightningBolt(canvas, w, h, events.get(0), now);
            // Layer 3: Gothic skyline occlusion (dome & spires crisply IN FRONT of the glowing clouds)
            if (skylineFgBitmap != null) {
                canvas.drawBitmap(skylineFgBitmap, wallpaperMatrix, bitmapPaint);
            }
        }

        // Layer 4: drifting sheets and depth-separated rain behind the Assassin.
        drawRainCurtains(canvas, w, h);
        drawRainLayers(canvas, w, h, 0, 1);

        // Layer 5: Hooded Assassin + stone parapet foreground cutout (IN FRONT OF city rain!)
        if (assassinFgBitmap != null) {
            canvas.drawBitmap(assassinFgBitmap, wallpaperMatrix, bitmapPaint);
        }

        // Layer 6: Sparse, soft, low-contrast foreground rain (in front of Assassin)
        drawRainLayers(canvas, w, h, 2, 2);
        drawSplashes(canvas);
    }

    private void updateCoverMatrices(int w, int h) {
        if (w == lastLayoutW && h == lastLayoutH) return;
        lastLayoutW = w;
        lastLayoutH = h;

        if (wallpaper != null) {
            int bw = wallpaper.getWidth();
            int bh = wallpaper.getHeight();
            if (bw > 0 && bh > 0) {
                float scale = Math.max(w / (float) bw, h / (float) bh);
                float dx = (w - bw * scale) * 0.5f;
                float dy = (h - bh * scale) * 0.5f;
                wallpaperMatrix.reset();
                wallpaperMatrix.postScale(scale, scale);
                wallpaperMatrix.postTranslate(dx, dy);
            }
        }
        if (cloudGlowBitmap != null && cloudBitmapShader != null) {
            cloudBitmapShader.setLocalMatrix(wallpaperMatrix);
        }
    }

    private void drawCloudFlashes(Canvas canvas, int w, int h,
                                  List<StormLightningEngine.FlashEvent> events, long now) {
        if (cloudBitmapShader == null) return;
        for (int i = 0; i < events.size(); i++) {
            StormLightningEngine.FlashEvent event = events.get(i);
            List<StormLightningEngine.CloudFlash> patches = event.patches;
            for (int p = 0; p < patches.size(); p++) {
                StormLightningEngine.CloudFlash patch = patches.get(p);
                float glow = patch.glowAt(event, now);
                if (glow <= 0.01f) continue;
                drawCloudGlowPool(
                        canvas,
                        patch.centerX * w,
                        patch.centerY * h,
                        patch.radiusX * w,
                        patch.radiusY * h,
                        Math.min(255, Math.round(glow * CLOUD_PEAK_ALPHA)));
            }
        }
    }

    /** A single jagged sky strike, lit only for the first part of the OK transition. */
    private void drawOkLightningBolt(Canvas canvas, int w, int h,
                                     StormLightningEngine.FlashEvent event, long now) {
        long age = now - event.createdAtMs;
        if (age < 0L || age > 680L) return;
        float fade = Math.min(1f, age / 75f) * (1f - age / 680f);
        int alpha = Math.max(0, Math.min(255, Math.round(fade * 245f)));
        // Begin below the quick-setting pills, in the open sky to the right of the character.
        float[] xs = {.78f, .75f, .775f, .735f, .75f, .71f, .72f};
        float[] ys = {.21f, .27f, .33f, .39f, .45f, .51f, .57f};
        Path bolt = new Path();
        bolt.moveTo(xs[0] * w, ys[0] * h);
        for (int i = 1; i < xs.length; i++) bolt.lineTo(xs[i] * w, ys[i] * h);
        Paint glow = rainPaint;
        glow.setStyle(Paint.Style.STROKE);
        glow.setStrokeCap(Paint.Cap.ROUND);
        glow.setStrokeJoin(Paint.Join.ROUND);
        glow.setColor(((alpha / 5) << 24) | 0x85aaff);
        glow.setStrokeWidth(Math.max(8f, w * .015f));
        canvas.drawPath(bolt, glow);
        glow.setColor((alpha << 24) | 0xe9f7ff);
        glow.setStrokeWidth(Math.max(2f, w * .0024f));
        canvas.drawPath(bolt, glow);
        Path branch = new Path();
        branch.moveTo(xs[3] * w, ys[3] * h);
        branch.lineTo(.79f * w, .44f * h);
        branch.lineTo(.77f * w, .49f * h);
        glow.setColor(((alpha * 3 / 4) << 24) | 0xd3edff);
        glow.setStrokeWidth(Math.max(1f, w * .0014f));
        canvas.drawPath(branch, glow);
    }

    private void drawCloudGlowPool(Canvas canvas, float cx, float cy,
                                   float rx, float ry, int alpha) {
        if (alpha <= 0 || rx <= 1f || ry <= 1f) return;
        RadialGradient radial = new RadialGradient(
                0f, 0f, 1f, CLOUD_FALLOFF_COLORS, CLOUD_FALLOFF_STOPS, Shader.TileMode.CLAMP);
        radialMatrix.reset();
        radialMatrix.postScale(rx, ry);
        radialMatrix.postTranslate(cx, cy);
        radial.setLocalMatrix(radialMatrix);

        cloudGlowPaint.setShader(new ComposeShader(cloudBitmapShader, radial, PorterDuff.Mode.DST_IN));
        cloudGlowPaint.setAlpha(alpha);
        canvas.drawRect(cx - rx, cy - ry, cx + rx, cy + ry, cloudGlowPaint);
    }

    private void drawRainLayers(Canvas canvas, int w, int h, int minLayer, int maxLayer) {
        StormLightningEngine.RainDrop[] drops = engine.rainDrops();
        int far = 0, mid = 0, fg = 0;
        for (int i = 0; i < drops.length; i++) {
            StormLightningEngine.RainDrop d = drops[i];
            if (d.layer < minLayer || d.layer > maxLayer) continue;

            float x0 = d.x * w;
            float y0 = d.y * h;
            float dy = d.length * h;
            float dx = dy * wind;
            float[] lines = d.layer == 0 ? rainFarLines : d.layer == 1 ? rainMidLines : rainFgLines;
            int at = d.layer == 0 ? far : d.layer == 1 ? mid : fg;
            lines[at++] = x0; lines[at++] = y0;
            lines[at++] = x0 + dx; lines[at++] = y0 + dy;
            if (d.layer == 0) far = at; else if (d.layer == 1) mid = at; else fg = at;
        }
        rainPaint.setStyle(Paint.Style.STROKE);
        rainPaint.setStrokeCap(Paint.Cap.ROUND);
        if (far > 0) {
            rainPaint.setColor(Color.argb(24, 155, 175, 198));
            rainPaint.setStrokeWidth(Math.max(.7f, .5f * density));
            canvas.drawLines(rainFarLines, 0, far, rainPaint);
        }
        if (mid > 0) {
            rainPaint.setColor(Color.argb(38, 170, 190, 210));
            rainPaint.setStrokeWidth(Math.max(.8f, .72f * density));
            canvas.drawLines(rainMidLines, 0, mid, rainPaint);
        }
        if (fg > 0) {
            rainPaint.setColor(Color.argb(42, 185, 202, 221));
            rainPaint.setStrokeWidth(Math.max(1f, .95f * density));
            canvas.drawLines(rainFgLines, 0, fg, rainPaint);
        }
    }

    private void drawRainCurtains(Canvas canvas, int w, int h) {
        rainPaint.setStyle(Paint.Style.STROKE);
        rainPaint.setStrokeCap(Paint.Cap.BUTT);
        for (StormLightningEngine.RainCurtain curtain : engine.curtains()) {
            float x = curtain.x * w;
            float drift = wind * h * .75f;
            rainPaint.setColor(Color.argb(curtain.alpha, 175, 190, 210));
            rainPaint.setStrokeWidth(curtain.width * w);
            canvas.drawLine(x, -.1f * h, x + drift, 1.1f * h, rainPaint);
        }
        rainPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    private void drawSplashes(Canvas canvas) {
        rainPaint.setStyle(Paint.Style.STROKE);
        rainPaint.setStrokeCap(Paint.Cap.ROUND);
        for (StormLightningEngine.RainSplash splash : engine.splashes()) {
            float progress = splash.age / splash.duration;
            if (progress > .68f) continue;
            splashPoint[0] = splash.x * 1280f;
            splashPoint[1] = splash.y * 720f;
            wallpaperMatrix.mapPoints(splashPoint);
            float x = splashPoint[0], y = splashPoint[1];
            int alpha = Math.round(44f * (1f - progress / .68f));
            rainPaint.setColor(Color.argb(alpha, 200, 219, 236));
            rainPaint.setStrokeWidth(Math.max(.8f, density * .6f));
            float spread = (splash.onSuit ? 4f : 7f) * density * progress;
            float rise = (splash.onSuit ? 6f : 9f) * density * progress;
            canvas.drawLine(x, y, x - spread, y - rise, rainPaint);
            canvas.drawLine(x, y, x + spread, y - rise * .75f, rainPaint);
            if (!splash.onSuit) canvas.drawLine(x - spread, y + 1f, x + spread, y + 1f, rainPaint);
        }
    }
}
