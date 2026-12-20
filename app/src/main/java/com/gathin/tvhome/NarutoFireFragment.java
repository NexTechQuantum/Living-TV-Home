package com.gathin.tvhome;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.badlogic.gdx.backends.android.AndroidFragmentApplication;

/** LibGDX runs only while the Naruto design is attached to Home. */
public final class NarutoFireFragment extends AndroidFragmentApplication {
    private NarutoFireGame game;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,
            @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        game = new NarutoFireGame();
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useAccelerometer = false;
        config.useCompass = false;
        config.useImmersiveMode = false;
        View surface = initializeForView(game, config);
        surface.setFocusable(false);
        surface.setFocusableInTouchMode(false);
        return surface;
    }

    void setFocus(float focus) {
        if (game != null) game.setFocus(focus);
    }
}
