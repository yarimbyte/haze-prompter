package io.github.yarimbyte.prompter.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;
import java.util.UUID;

/** Writes one text, new, kept or shared from another app. There is no save button: leaving the screen keeps it. */
public final class EditActivity extends Activity {

    private static final String ID = "id";

    private TextStore store;
    private EditText title;
    private EditText body;
    private String id;
    private Draft draft;
    private boolean deleted;

    /** {@code id} null for a new text. */
    static Intent edit(Context context, String id) {
        return new Intent(context, EditActivity.class).putExtra(ID, id);
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.edit);
        Bars.pad(findViewById(R.id.root));
        store = new TextStore(this);
        title = findViewById(R.id.title);
        body = findViewById(R.id.body);
        // The file keeps the words; a long text in the saved state would be more than Android carries.
        title.setSaveEnabled(false);
        body.setSaveEnabled(false);

        boolean shared = Intent.ACTION_SEND.equals(getIntent().getAction());
        id = saved != null ? saved.getString(ID) : shared ? null : getIntent().getStringExtra(ID);
        Texts.Text text = id == null ? null : store.read().find(id);
        // A name for a new text is made only here: another app must not choose it.
        if (text == null && saved == null) id = UUID.randomUUID().toString();
        draft = new Draft(text != null ? text : new Texts.Text(id, "", ""));
        if (text != null) {
            fill(text);
        } else if (shared && saved == null) {
            CharSequence words = getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (words == null) {
                say(R.string.shared_empty);
            } else {
                String subject = getIntent().getStringExtra(Intent.EXTRA_SUBJECT);
                title.setText(subject);
                body.setText(words.toString());
            }
        }
        findViewById(R.id.delete).setOnClickListener(v -> askDelete());
        findViewById(R.id.start).setOnClickListener(v -> start());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::leave);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Texts.Text stored = store.read().find(id);
        switch (draft.returned(stored, title(), body())) {
            case RELOAD:
                draft.kept(stored);
                fill(stored);
                break;
            case CLOSE:
                finish();
                break;
            default:
        }
    }

    @SuppressWarnings("deprecation") // Android 13 and newer call the callback registered in onCreate instead.
    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        leave();
    }

    /** Stays when the phone cannot keep the words: closing would lose them. */
    private void leave() {
        if (keep()) finish();
    }

    private void fill(Texts.Text text) {
        title.setText(text.title);
        body.setText(text.body);
    }

    private String title() {
        return title.getText().toString();
    }

    private String body() {
        return body.getText().toString();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(ID, id);
    }

    @Override
    protected void onPause() {
        super.onPause();
        keep();
    }

    private void start() {
        if (body().isBlank()) {
            say(R.string.no_words);
        } else if (keep()) {
            startActivity(MainActivity.start(this, id));
            finish();
        }
    }

    /** @return false when the text could not be kept; the reader is told and the words stay on the screen. */
    private boolean keep() {
        if (deleted || !draft.changed(title(), body())) return true;
        Texts texts = store.read();
        Texts.Text text = new Texts.Text(id, title(), body());
        if (!texts.put(text)) return true;
        if (store.write(texts)) {
            draft.kept(text);
            return true;
        }
        say(R.string.not_saved);
        return false;
    }

    private void askDelete() {
        new AlertDialog.Builder(this)
            .setMessage(R.string.delete_ask)
            .setPositiveButton(R.string.delete, (d, which) -> delete())
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void delete() {
        Texts texts = store.read();
        if (texts.remove(id) && !store.write(texts)) {
            say(R.string.not_saved);
            return;
        }
        deleted = true;
        finish();
    }

    private void say(int text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
