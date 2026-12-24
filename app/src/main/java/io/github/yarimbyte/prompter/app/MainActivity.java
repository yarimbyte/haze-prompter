package io.github.yarimbyte.prompter.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import io.github.yarimbyte.prompter.Prompter;
import io.github.yarimbyte.prompter.Script;
import java.util.List;

/** The texts. Tapping one puts it over the camera; every start goes through here, so the permission is asked in one place. */
public final class MainActivity extends Activity {

    private static final String START = "start";
    private static final String WAITING = "waiting";
    private static final String ASKED = "asked";

    private TextStore store;
    /** The text to start as soon as this screen is in front and the permission is there. */
    private String waiting;
    /** The user went to the phone's settings for {@link #waiting}; coming back without the permission means "not now". */
    private boolean asked;
    private AlertDialog explanation;

    /** The intent that shows this screen and starts a text on it. */
    static Intent start(Context context, String id) {
        return new Intent(context, MainActivity.class)
            .putExtra(START, id)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.main);
        Bars.pad(findViewById(R.id.root));
        store = new TextStore(this);
        ListView list = findViewById(R.id.list);
        list.setEmptyView(findViewById(R.id.empty));
        findViewById(R.id.add).setOnClickListener(v -> startActivity(EditActivity.edit(this, null)));
        if (saved == null) {
            // Opened again from the recent apps, the phone repeats the old intent; the camera must not open by itself.
            boolean repeated = (getIntent().getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0;
            waiting = repeated ? null : getIntent().getStringExtra(START);
        } else {
            waiting = saved.getString(WAITING);
            asked = saved.getBoolean(ASKED);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String id = intent.getStringExtra(START);
        if (id != null) {
            waiting = id;
            asked = false;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(WAITING, waiting);
        out.putBoolean(ASKED, asked);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Texts texts = store.read();
        ListView list = findViewById(R.id.list);
        list.setAdapter(new Rows(this, texts.all()));
        list.setOnItemClickListener((parent, view, position, id) -> begin(((Texts.Text) parent.getItemAtPosition(position)).id));
        if (waiting == null) return;
        if (asked && !Prompter.allowed(this)) waiting = null;
        else begin(waiting);
    }

    @Override
    protected void onDestroy() {
        if (explanation != null) explanation.dismiss();
        super.onDestroy();
    }

    private void begin(String id) {
        Texts.Text text = store.read().find(id);
        waiting = null;
        asked = false;
        if (explanation != null) explanation.dismiss();
        if (text == null) return;
        Script script = new Script(text.body);
        if (script.words() == 0) {
            say(R.string.no_words);
        } else if (Prompter.allowed(this)) {
            Prompter.show(this, script);
            if (!Prompter.openCamera(this)) say(R.string.no_camera);
        } else {
            waiting = id;
            explain();
        }
    }

    /** Says what the permission is for before the phone's own page, which only names the app. */
    private void explain() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
            .setTitle(R.string.permission_title)
            .setMessage(Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM ? R.string.permission_restricted : R.string.permission_text)
            .setPositiveButton(R.string.permission_open, (d, which) -> {
                asked = true;
                if (!Prompter.askPermission(this)) say(R.string.permission_missing);
            })
            .setOnCancelListener(d -> waiting = null);
        // Android 15 keeps the switch grey for an app that came from outside a store, until this page allows it.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            dialog.setNeutralButton(R.string.permission_app_info, (d, which) -> {
                asked = true;
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
            });
        }
        explanation = dialog.show();
    }

    private void say(int text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private static final class Rows extends ArrayAdapter<Texts.Text> {

        Rows(Context context, List<Texts.Text> texts) {
            super(context, R.layout.row, R.id.name, texts);
        }

        @Override
        public View getView(int position, View reused, ViewGroup parent) {
            View row = super.getView(position, reused, parent);
            Texts.Text text = getItem(position);
            ((TextView) row.findViewById(R.id.name)).setText(text.name());
            ((TextView) row.findViewById(R.id.length)).setText(Prompter.length(getContext(), new Script(text.body)));
            row.findViewById(R.id.edit).setOnClickListener(v -> getContext().startActivity(EditActivity.edit(getContext(), text.id)));
            return row;
        }
    }
}
