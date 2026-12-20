package com.gathin.tvhome;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Full-screen, remote-friendly gallery of artwork bundled with Living TV Home. */
public final class DesignPickerActivity extends Activity {
    private LinearLayout designRow;
    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_design_picker);
        LinearLayout row = findViewById(R.id.designRow);
        designRow = row;
        String selected = DesignCatalog.selected(this);
        View focus = null;
        View previous = null;
        for (DesignCatalog.Design design : DesignCatalog.DESIGNS) {
            View card = addCard(row, design.id, design.label, design.description, design.image,
                    design.id.equals(selected));
            if (previous != null) linkFocus(previous, card);
            previous = card;
            if (design.id.equals(selected)) focus = card;
        }
        View noDesign = addCard(row, DesignCatalog.NONE, R.string.design_none,
                R.string.design_none_description, 0, DesignCatalog.NONE.equals(selected));
        if (previous != null) linkFocus(previous, noDesign);
        if (focus == null) focus = noDesign;
        focus.requestFocus();
    }

    private View addCard(LinearLayout row, String id, int title, int description,
                         int image, boolean selected) {
        int position = row.getChildCount();
        View card = getLayoutInflater().inflate(R.layout.item_design_card, row, false);
        card.setId(View.generateViewId());
        ImageView preview = card.findViewById(R.id.designImage);
        EyeTrackerView motionPreview = null;
        NarutoChakraView narutoPreview = null;
        if (DesignCatalog.hasNinjaEyes(id)) {
            preview.setVisibility(View.GONE);
            motionPreview = new EyeTrackerView(this, null);
            motionPreview.setPreviewDesign(id);
            ((FrameLayout) preview.getParent()).addView(motionPreview, 0,
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
        } else if (DesignCatalog.NARUTO.equals(id)) {
            preview.setVisibility(View.GONE);
            narutoPreview = new NarutoChakraView(this, null);
            ((FrameLayout) preview.getParent()).addView(narutoPreview, 0,
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
            narutoPreview.setActive(true);
        } else if (image != 0) preview.setImageResource(image);
        ((TextView) card.findViewById(R.id.designTitle)).setText(title);
        ((TextView) card.findViewById(R.id.designDescription)).setText(description);
        card.findViewById(R.id.designBadge).setVisibility(selected ? View.VISIBLE : View.GONE);
        card.setSelected(selected);
        card.setContentDescription(getString(title) + (selected ? ", " + getString(R.string.design_selected) : ""));
        EyeTrackerView eyes = motionPreview;
        card.setOnFocusChangeListener((view, focused) -> {
            view.animate().scaleX(focused ? 1.035f : 1f).scaleY(focused ? 1.035f : 1f)
                    .setDuration(150).start();
            if (focused && eyes != null) eyes.trackDockPosition(position,
                    DesignCatalog.DESIGNS.length + 1);
        });
        card.setOnClickListener(v -> choose(id));
        row.addView(card);
        return card;
    }

    private static void linkFocus(View left, View right) {
        left.setNextFocusRightId(right.getId());
        right.setNextFocusLeftId(left.getId());
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && designRow != null &&
                (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT ||
                 event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT)) {
            View focused = getCurrentFocus();
            for (int i = 0; i < designRow.getChildCount(); i++) {
                if (designRow.getChildAt(i) != focused) continue;
                int next = i + (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1);
                if (next >= 0 && next < designRow.getChildCount()) {
                    View target = designRow.getChildAt(next);
                    if (!target.requestFocus()) target.requestFocusFromTouch();
                    return true;
                }
                break;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private void choose(String id) {
        SharedPreferences preferences = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor edit = preferences.edit().putString(DesignCatalog.KEY, id);
        if (DesignCatalog.NONE.equals(id))
            edit.putString(Config.WALLPAPER_CHOICE_KEY, WallpaperRotation.CHOICE_NONE);
        else edit.remove(Config.WALLPAPER_CHOICE_KEY);
        edit.putLong(Config.SETTINGS_REVISION_KEY,
                preferences.getLong(Config.SETTINGS_REVISION_KEY, 0) + 1).apply();
        setResult(RESULT_OK);
        finish();
    }
}
