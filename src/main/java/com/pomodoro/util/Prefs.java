package com.pomodoro.util;

import java.util.prefs.Preferences;

public class Prefs {
    private static final Preferences P = Preferences.userRoot().node("com.pomodoro");

    public static void putBool(String k, boolean v) { P.putBoolean(k, v); }
    public static boolean getBool(String k, boolean def) { return P.getBoolean(k, def); }

    public static void putInt(String k, int v) { P.putInt(k, v); }
    public static int getInt(String k, int def) { return P.getInt(k, def); }
}