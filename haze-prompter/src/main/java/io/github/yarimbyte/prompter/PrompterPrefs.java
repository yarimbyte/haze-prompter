package io.github.yarimbyte.prompter;

import android.content.Context;
import android.content.SharedPreferences;

/** What was set last: speed, text size and the window's place, upright and on its side apart. Never the text. */
final class PrompterPrefs {

    private static final String NAME = "haze-prompter";
    private static final String SPEED = "speed";
    private static final String TEXT_SP = "textSp";

    private final SharedPreferences prefs;

    PrompterPrefs(Context context) {
        prefs = context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    int speed() {
        return ScrollPlan.speed(prefs.getInt(SPEED, ScrollPlan.DEFAULT_SPEED));
    }

    void speed(int wordsPerMinute) {
        prefs.edit().putInt(SPEED, wordsPerMinute).apply();
    }

    int textSp() {
        return ScrollPlan.textSp(prefs.getInt(TEXT_SP, ScrollPlan.DEFAULT_TEXT_SP));
    }

    void textSp(int sp) {
        prefs.edit().putInt(TEXT_SP, sp).apply();
    }

    /** Null until the window was moved or resized in this hold. */
    WindowPlan.Place place(WindowPlan.Hold hold) {
        String key = key(hold);
        if (!prefs.contains(key + "x")) return null;
        return new WindowPlan.Place(prefs.getFloat(key + "x", 0), prefs.getFloat(key + "y", 0), prefs.getFloat(key + "w", 0), prefs.getFloat(key + "h", 0));
    }

    void place(WindowPlan.Hold hold, WindowPlan.Place place) {
        String key = key(hold);
        prefs.edit().putFloat(key + "x", place.x).putFloat(key + "y", place.y).putFloat(key + "w", place.width).putFloat(key + "h", place.height).apply();
    }

    private static String key(WindowPlan.Hold hold) {
        return hold == WindowPlan.Hold.UPRIGHT ? "upright." : "side.";
    }
}
