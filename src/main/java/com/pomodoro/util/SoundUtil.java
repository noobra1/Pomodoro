package com.pomodoro.util;

import javafx.scene.media.AudioClip;
import java.awt.Toolkit;
import java.net.URL;

public class SoundUtil {

    private static AudioClip ALARM;

    static {
        try {
            URL url = SoundUtil.class.getResource("/com/pomodoro/alarm.wav");
            System.out.println("DEBUG: alarm.wav URL = " + url); // should NOT be null
            if (url != null) {
                ALARM = new AudioClip(url.toExternalForm());
                ALARM.setVolume(1.0);      // max volume inside app
                ALARM.setPriority(1);      // higher than default
                ALARM.setCycleCount(1);
                System.out.println("DEBUG: AudioClip loaded OK");
            } else {
                System.out.println("DEBUG: alarm.wav NOT found on classpath");
            }
        } catch (Throwable t) {
            System.out.println("DEBUG: AudioClip init failed: " + t);
            ALARM = null;
        }
    }

    public static void playAlarm() {
        try {
            if (ALARM != null) {
                ALARM.play();
                System.out.println("DEBUG: AudioClip.play() invoked");
                return;
            }
        } catch (Throwable t) {
            System.out.println("DEBUG: AudioClip.play() failed: " + t);
        }
        // Fallback
        try {
            Toolkit.getDefaultToolkit().beep();
            System.out.println("DEBUG: Fallback Toolkit.beep() invoked");
        } catch (Throwable ignored) {}
    }
}