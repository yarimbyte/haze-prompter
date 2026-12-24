package io.github.yarimbyte.prompter;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.drawable.Icon;
import android.hardware.display.DisplayManager;
import android.media.AudioManager;
import android.media.AudioRecordingConfiguration;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.ContextThemeWrapper;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

/**
 * The prompter's window: the script over the phone's own camera app, so the video keeps the camera's full
 * quality and the app asks for neither camera nor microphone. The window takes touches only inside itself; the camera
 * under it keeps the focus and its buttons.
 *
 * <p>A foreground service while the window is up: without it the phone may stop the app in the middle of a recording.
 * The text lives only in memory and goes with the window.
 */
public final class PrompterService extends Service {

    private static final int NOTIFICATION_ID = 4246;
    private static final String CHANNEL = "prompter";
    private static final String ACTION_CLOSE = "io.github.yarimbyte.prompter.CLOSE";
    private static final int COUNTDOWN = 3;
    private static final int MIN_WIDTH_DP = 264;
    private static final int MIN_HEIGHT_DP = 200;

    /** The script to show, handed over in the process: an intent would copy the text into the system. */
    private static Script next;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::countDown;

    /** Hears every turn of the screen; a configuration change is not promised for a flip from one side to the other. */
    private final DisplayManager.DisplayListener turns = new DisplayManager.DisplayListener() {
        @Override
        public void onDisplayAdded(int id) {}

        @Override
        public void onDisplayRemoved(int id) {}

        @Override
        public void onDisplayChanged(int id) {
            if (id != Display.DEFAULT_DISPLAY || window == null || (hold() == placedHold && screen().equals(placedScreen))) return;
            place();
            windows.updateViewLayout(window, params);
        }
    };

    /**
     * The script starts and stops with the camera's recording. Android tells every app, without a permission, that some app
     * records sound and as what; not which app, and nothing of the sound. A camera app records a video as CAMCORDER
     * (measured with Samsung's), so a video without sound is not noticed.
     */
    private final AudioManager.AudioRecordingCallback recordings = new AudioManager.AudioRecordingCallback() {
        @Override
        public void onRecordingConfigChanged(List<AudioRecordingConfiguration> now) {
            if (window == null) return;
            switch (take.now(video(now))) {
                case STARTED:
                    play();
                    break;
                case ENDED:
                    if (playing) pause();
                    break;
                default:
            }
        }
    };

    private AudioManager audio;
    private Take take;
    private WindowManager windows;
    private Display display;
    private PrompterPrefs prefs;
    private Script script;
    private View window;
    private WindowManager.LayoutParams params;
    private WindowPlan.Hold placedHold;
    private Point placedScreen;
    private ScriptView text;
    private View controls;
    /** The four corners to pull, on the screen only while the script stands still. */
    private View grips;
    private TextView countdown;
    private TextView speedLabel;
    private int speed;
    private int textSp;
    private int left;
    private boolean playing;

    /** Main thread, from a visible activity, with the overlay permission given. */
    static void show(Context context, Script script) {
        next = script;
        context.startForegroundService(new Intent(context, PrompterService.class));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windows = getSystemService(WindowManager.class);
        DisplayManager displays = getSystemService(DisplayManager.class);
        display = displays.getDisplay(Display.DEFAULT_DISPLAY);
        displays.registerDisplayListener(turns, main);
        audio = getSystemService(AudioManager.class);
        take = new Take(video(audio.getActiveRecordingConfigurations()));
        audio.registerAudioRecordingCallback(recordings, main);
        prefs = new PrompterPrefs(this);
        speed = prefs.speed();
        textSp = prefs.textSp();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification());
        }
        if (next != null) {
            script = next;
            next = null;
        }
        boolean close = intent != null && ACTION_CLOSE.equals(intent.getAction());
        if (close || script == null) {
            stopSelf();
        } else if (!Settings.canDrawOverlays(this) || !open()) {
            Toast.makeText(this, R.string.prompter_refused, Toast.LENGTH_LONG).show();
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private static boolean video(List<AudioRecordingConfiguration> recordings) {
        for (AudioRecordingConfiguration recording : recordings) {
            if (recording.getClientAudioSource() == MediaRecorder.AudioSource.CAMCORDER) return true;
        }
        return false;
    }

    private boolean open() {
        pause();
        if (window == null) {
            window = LayoutInflater.from(new ContextThemeWrapper(this, R.style.PrompterWindow)).inflate(R.layout.prompter_window, null);
            bind();
            params = layout();
            place();
            try {
                windows.addView(window, params);
            } catch (RuntimeException e) {
                // BadTokenException or a SecurityException: the permission went or the system refused the window.
                window = null;
                return false;
            }
        }
        text.show(script);
        showSpeed();
        return true;
    }

    private void bind() {
        text = window.findViewById(R.id.prompter_text);
        controls = window.findViewById(R.id.prompter_controls);
        grips = window.findViewById(R.id.prompter_grips);
        countdown = window.findViewById(R.id.prompter_countdown);
        speedLabel = window.findViewById(R.id.prompter_speed);
        controls.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) -> {
            if (!playing) text.covered(b - t);
        });
        text.speed(speed);
        text.textSp(textSp);
        text.listen(new ScriptView.Listener() {
            @Override
            public void onTap() {
                if (playing) pause();
                else play();
            }

            @Override
            public void onEnd() {
                pause();
            }
        });
        window.findViewById(R.id.prompter_start).setOnClickListener(v -> play());
        window.findViewById(R.id.prompter_close).setOnClickListener(v -> stopSelf());
        window.findViewById(R.id.prompter_restart).setOnClickListener(v -> text.toStart());
        window.findViewById(R.id.prompter_slower).setOnClickListener(v -> changeSpeed(-ScrollPlan.SPEED_STEP));
        window.findViewById(R.id.prompter_faster).setOnClickListener(v -> changeSpeed(ScrollPlan.SPEED_STEP));
        window.findViewById(R.id.prompter_smaller).setOnClickListener(v -> changeText(-ScrollPlan.TEXT_STEP));
        window.findViewById(R.id.prompter_larger).setOnClickListener(v -> changeText(ScrollPlan.TEXT_STEP));
        drag(window.findViewById(R.id.prompter_move), null);
        drag(window.findViewById(R.id.prompter_top_left), WindowPlan.Corner.TOP_LEFT);
        drag(window.findViewById(R.id.prompter_top_right), WindowPlan.Corner.TOP_RIGHT);
        drag(window.findViewById(R.id.prompter_bottom_left), WindowPlan.Corner.BOTTOM_LEFT);
        drag(window.findViewById(R.id.prompter_bottom_right), WindowPlan.Corner.BOTTOM_RIGHT);
    }

    private void play() {
        // The recording can start it while a finger is still on the button.
        if (playing) return;
        if (text.atEnd()) text.toStart();
        playing = true;
        window.setKeepScreenOn(true);
        controls.setVisibility(View.GONE);
        grips.setVisibility(View.GONE);
        window.setBackground(null);
        text.covered(0);
        if (text.atStart()) {
            left = COUNTDOWN + 1;
            countDown();
        } else {
            text.start();
        }
    }

    private void countDown() {
        left--;
        countdown.setVisibility(left > 0 ? View.VISIBLE : View.GONE);
        if (left > 0) {
            countdown.setText(String.valueOf(left));
            main.postDelayed(tick, 1000);
        } else {
            text.start();
        }
    }

    private void pause() {
        playing = false;
        main.removeCallbacks(tick);
        if (window == null) return;
        window.setKeepScreenOn(false);
        text.stop();
        countdown.setVisibility(View.GONE);
        controls.setVisibility(View.VISIBLE);
        grips.setVisibility(View.VISIBLE);
        window.setBackgroundResource(R.drawable.prompter_window_edge);
        text.covered(controls.getHeight());
    }

    private void changeSpeed(int by) {
        speed = ScrollPlan.speed(speed + by);
        prefs.speed(speed);
        text.speed(speed);
        showSpeed();
    }

    private void changeText(int by) {
        textSp = ScrollPlan.textSp(textSp + by);
        prefs.textSp(textSp);
        text.textSp(textSp);
    }

    private void showSpeed() {
        speedLabel.setText(getString(R.string.prompter_speed, speed, Prompter.length(this, script, speed)));
    }

    /** Moves the window with the finger on {@code handle}, or pulls {@code corner}; the place is kept when the finger lifts. */
    @SuppressLint("ClickableViewAccessibility") // A handle is dragged; there is nothing to click.
    private void drag(View handle, WindowPlan.Corner corner) {
        handle.setOnTouchListener(new View.OnTouchListener() {
            private float fromX;
            private float fromY;
            private WindowPlan.Box from;
            private WindowPlan.Hold held;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                // The phone turned under the finger: the drag belongs to the other place and ends here.
                if (from != null && hold() != held) from = null;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        held = hold();
                        fromX = event.getRawX();
                        fromY = event.getRawY();
                        from = new WindowPlan.Box(params.x, params.y, params.width, params.height);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (from == null) return true;
                        int dx = Math.round(event.getRawX() - fromX);
                        int dy = Math.round(event.getRawY() - fromY);
                        put(corner == null ? move(from, dx, dy) : pull(from, corner, dx, dy));
                        windows.updateViewLayout(window, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (from == null) return true;
                        from = null;
                        Point screen = screen();
                        prefs.place(held, WindowPlan.place(new WindowPlan.Box(params.x, params.y, params.width, params.height), held, screen.x, screen.y));
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    /** The kept place for how the phone is held now, or the first one beside the camera. */
    private void place() {
        Point screen = screen();
        WindowPlan.Hold hold = hold();
        placedHold = hold;
        placedScreen = screen;
        WindowPlan.Place place = prefs.place(hold);
        if (place == null) place = WindowPlan.first(hold, screen.x, screen.y, cutout(hold));
        put(WindowPlan.box(place, hold, screen.x, screen.y, dp(MIN_WIDTH_DP), dp(MIN_HEIGHT_DP)));
    }

    private WindowPlan.Box move(WindowPlan.Box from, int dx, int dy) {
        Point screen = screen();
        WindowPlan.Box to = new WindowPlan.Box(from.x + dx, from.y + dy, from.width, from.height);
        return WindowPlan.fit(to, screen.x, screen.y, dp(MIN_WIDTH_DP), dp(MIN_HEIGHT_DP));
    }

    private WindowPlan.Box pull(WindowPlan.Box from, WindowPlan.Corner corner, int dx, int dy) {
        Point screen = screen();
        return WindowPlan.resize(from, corner, dx, dy, screen.x, screen.y, dp(MIN_WIDTH_DP), dp(MIN_HEIGHT_DP));
    }

    private void put(WindowPlan.Box box) {
        params.x = box.x;
        params.y = box.y;
        params.width = box.width;
        params.height = box.height;
    }

    private WindowPlan.Hold hold() {
        Point screen = screen();
        if (screen.x <= screen.y) return WindowPlan.Hold.UPRIGHT;
        return display.getRotation() == Surface.ROTATION_270 ? WindowPlan.Hold.TOP_RIGHT : WindowPlan.Hold.TOP_LEFT;
    }

    @SuppressWarnings("deprecation") // WindowMetrics needs a window context; a service has none on every supported version.
    private Point screen() {
        Point size = new Point();
        display.getRealSize(size);
        return size;
    }

    private int cutout(WindowPlan.Hold hold) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return 0;
        DisplayCutout cutout = display.getCutout();
        if (cutout == null) return 0;
        switch (hold) {
            case TOP_LEFT:
                return cutout.getSafeInsetLeft();
            case TOP_RIGHT:
                return cutout.getSafeInsetRight();
            default:
                return cutout.getSafeInsetTop();
        }
    }

    private static WindowManager.LayoutParams layout() {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        // Up to the camera itself: the place is counted from the screen's own corner, not from under the status bar.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            params.setFitInsetsTypes(0);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        params.setTitle("HazePrompter");
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private Notification notification() {
        NotificationChannel channel = new NotificationChannel(CHANNEL, getString(R.string.prompter_title), NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
        PendingIntent close = PendingIntent.getService(
            this, NOTIFICATION_ID, new Intent(this, PrompterService.class).setAction(ACTION_CLOSE), PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.prompter_mark)
            .setContentTitle(getString(R.string.prompter_open))
            .setOngoing(true)
            .addAction(new Notification.Action.Builder((Icon) null, getString(R.string.prompter_close), close).build())
            .build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        getSystemService(DisplayManager.class).unregisterDisplayListener(turns);
        audio.unregisterAudioRecordingCallback(recordings);
        pause();
        if (window != null) {
            try {
                windows.removeViewImmediate(window);
            } catch (RuntimeException ignored) {
                // Already gone with its window token.
            }
            window = null;
        }
        super.onDestroy();
    }
}
