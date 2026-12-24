package io.github.yarimbyte.prompter;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.Settings;

/**
 * Shows a script over the phone's camera app. Call from the main thread:
 *
 * <pre>
 * if (!Prompter.allowed(this)) {
 *     Prompter.askPermission(this);
 * } else {
 *     Prompter.show(this, new Script(text));
 *     Prompter.openCamera(this);
 * }
 * </pre>
 */
public final class Prompter {

    private Prompter() {}

    /** Whether the phone lets the app draw over other apps. */
    public static boolean allowed(Context context) {
        return Settings.canDrawOverlays(context);
    }

    /**
     * Opens the phone's own page for that permission; look at {@link #allowed} again in {@code onResume}.
     *
     * @return false when the phone has no such page
     */
    public static boolean askPermission(Activity activity) {
        return open(activity, new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.fromParts("package", activity.getPackageName(), null)));
    }

    /**
     * Puts the window up, standing still at the start of the script; a window already there takes the new script. The
     * phone lets this happen only while {@code activity} is on the screen.
     */
    public static void show(Activity activity, Script script) {
        if (script.words() == 0) throw new IllegalArgumentException("The script has no words.");
        PrompterService.show(activity, script);
    }

    /**
     * Opens the phone's camera app, ready to record a video.
     *
     * @return false when there is none; the window stays, and the reader can open a camera app by hand
     */
    public static boolean openCamera(Activity activity) {
        return open(activity, new Intent(MediaStore.INTENT_ACTION_VIDEO_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    /** Takes the window away. */
    public static void close(Context context) {
        context.stopService(new Intent(context, PrompterService.class));
    }

    /** How long the script takes at the speed set last: "4 min 20 s". */
    public static String length(Context context, Script script) {
        return length(context, script, new PrompterPrefs(context).speed());
    }

    static String length(Context context, Script script, int speed) {
        int seconds = ScrollPlan.seconds(script.words(), speed);
        return seconds < 60
            ? context.getString(R.string.prompter_seconds, seconds)
            : context.getString(R.string.prompter_minutes, seconds / 60, seconds % 60);
    }

    private static boolean open(Activity activity, Intent intent) {
        try {
            activity.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }
}
