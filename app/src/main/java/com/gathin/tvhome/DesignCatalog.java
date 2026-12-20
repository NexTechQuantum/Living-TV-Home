package com.gathin.tvhome;

import android.content.Context;

/** Wallpapers shipped with this app. Add future designs here and in drawable-nodpi. */
final class DesignCatalog {
    static final String KEY = "living_design";
    static final String NINJA = "ninja";
    static final String NINJA_CLASSIC = "ninja_classic";
    static final String INOSUKE = "inosuke";
    static final String STORM = "storm";
    static final String NARUTO = "naruto";
    static final String NONE = "none";

    private DesignCatalog() { }

    static final class Design {
        final String id;
        final int label;
        final int description;
        final int image;
        final boolean ninjaEyes;
        final String activationSound;

        Design(String id, int label, int description, int image, boolean ninjaEyes,
               String activationSound) {
            this.id = id;
            this.label = label;
            this.description = description;
            this.image = image;
            this.ninjaEyes = ninjaEyes;
            this.activationSound = activationSound;
        }
    }

    static final Design[] DESIGNS = {
            new Design(NINJA_CLASSIC, R.string.design_ninja, R.string.design_ninja_description,
                    R.drawable.ninja_wallpaper, true, "classic_activation_local"),
            // Keep the existing id so owners who selected the current design stay on Mangekyo.
            new Design(NINJA, R.string.design_ninja_mangekyo, R.string.design_ninja_mangekyo_description,
                    R.drawable.ninja_wallpaper, true, "ninja_activation_local"),
            new Design(INOSUKE, R.string.design_inosuke, R.string.design_inosuke_description,
                    R.drawable.inosuke_wallpaper, false, "inosuke_activation_local"),
            new Design(STORM, R.string.design_storm, R.string.design_storm_description,
                    R.drawable.storm_city_wallpaper, false, "storm_activation_local"),
            new Design(NARUTO, R.string.design_naruto, R.string.design_naruto_description,
                    R.drawable.naruto_preview, false, "naruto_rasengan_local"),
            // Future example: new Design("terminator", R.string.design_terminator,
            //         R.string.design_terminator_description,
            //         R.drawable.terminator_wallpaper, false, "terminator_activation_local"),
    };

    static String selected(Context context) {
        return context.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE)
                .getString(KEY, NINJA);
    }

    static Design find(String id) {
        for (Design design : DESIGNS) if (design.id.equals(id)) return design;
        return null;
    }

    static boolean hasNinjaEyes(String id) {
        Design design = find(id);
        return design != null && design.ninjaEyes;
    }
}
