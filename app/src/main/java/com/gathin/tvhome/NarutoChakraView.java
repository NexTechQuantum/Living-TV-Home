package com.gathin.tvhome;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

/** Hosts the LibGDX Naruto scene behind Home's native controls. */
public final class NarutoChakraView extends FrameLayout {
    private static final String FRAGMENT_TAG = "naruto-fire-scene";
    private NarutoFireFragment fragment;
    private NarutoFxOverlay overlay;
    private float focus;

    public NarutoChakraView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void setActive(boolean active) {
        setVisibility(active ? View.VISIBLE : View.GONE);
        if (active && fragment == null && getContext() instanceof FragmentActivity) {
            FragmentActivity activity = (FragmentActivity) getContext();
            Fragment restored = activity.getSupportFragmentManager().findFragmentByTag(FRAGMENT_TAG);
            if (restored instanceof NarutoFireFragment) {
                fragment = (NarutoFireFragment) restored;
            } else {
                fragment = new NarutoFireFragment();
                activity.getSupportFragmentManager().beginTransaction()
                        .replace(getId(), fragment, FRAGMENT_TAG).commitNow();
            }
        }
        if (active && overlay == null) {
            overlay = new NarutoFxOverlay(getContext());
            addView(overlay, new FrameLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
        if (overlay != null) overlay.setActive(active);
        if (fragment != null) fragment.setFocus(focus);
    }

    void trackDockPosition(int position, int columns) {
        if (columns > 1) setFocus((position + .5f) * 2f / columns - 1f);
    }

    void trackScreenX(float screenX) {
        if (getWidth() > 0) setFocus((screenX / getWidth() - .5f) * 2f);
    }

    private void setFocus(float value) {
        focus = Math.max(-1f, Math.min(1f, value));
        if (fragment != null) fragment.setFocus(focus);
    }
}
