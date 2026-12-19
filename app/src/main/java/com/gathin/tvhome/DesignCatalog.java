package com.gathin.tvhome;

import android.content.Context;

/** Wallpapers shipped with this app. Add future designs here and in drawable-nodpi. */
final class DesignCatalog {
    static final String KEY = "living_design";
    static final String NINJA = "ninja";
    static final String NONE = "none";

    private DesignCatalog() { }

    static final class Design {
        final String id;
        final int label;
        final int image;
        final boolean ninjaEyes;

        Design(String id, int label, int image, boolean ninjaEyes) {
            this.id = id;
            this.label = label;
            this.image = image;
            this.ninjaEyes = ninjaEyes;
        }
    }

    static final Design[] DESIGNS = {
            new Design(NINJA, R.string.design_ninja, R.drawable.ninja_wallpaper, true),
            // Future example: new Design("terminator", R.string.design_terminator,
            //         R.drawable.terminator_wallpaper, false),
    };

    static String selected(Context context) {
        return context.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE)
                .getString(KEY, NINJA);
    }

    static Design find(String id) {
        for (Design design : DESIGNS) if (design.id.equals(id)) return design;
        return null;
    }
}
