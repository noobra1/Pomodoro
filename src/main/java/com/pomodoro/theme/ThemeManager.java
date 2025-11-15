package com.pomodoro.theme;

import com.pomodoro.util.Prefs;
import javafx.scene.Scene;

public class ThemeManager {
    private static boolean dark = Prefs.getBool("darkMode", false);

    public static void init(Scene scene) { apply(scene); }

    public static void toggle(Scene scene) {
        dark = !dark;
        Prefs.putBool("darkMode", dark);
        apply(scene);
    }

    public static boolean isDarkMode() { return dark; }

    public static void apply(Scene scene) {
        scene.getStylesheets().clear();
        var base  = ThemeManager.class.getResource("/com/pomodoro/style.css").toExternalForm();
        var theme = (dark
                ? ThemeManager.class.getResource("/com/pomodoro/dark.css")
                : ThemeManager.class.getResource("/com/pomodoro/light.css")).toExternalForm();
        scene.getStylesheets().addAll(base, theme);
    }
}