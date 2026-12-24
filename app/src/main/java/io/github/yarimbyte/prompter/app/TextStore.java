package io.github.yarimbyte.prompter.app;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import android.widget.Toast;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.JSONException;

/** Keeps the texts in one file of the app's own folder. Main thread only: the file is small and has one writer. */
final class TextStore {

    private static final String TAG = "Prompter";

    private final Context context;
    private final File file;

    TextStore(Context context) {
        this.context = context;
        file = new File(context.getFilesDir(), "texts.json");
    }

    Texts read() {
        try {
            return Texts.parse(new String(new AtomicFile(file).readFully(), StandardCharsets.UTF_8));
        } catch (FileNotFoundException e) {
            return new Texts();
        } catch (IOException | JSONException e) {
            // The next save would write over it; set aside, it can still be recovered. Only the kind of error is
            // logged: its message can hold the texts.
            boolean kept = file.renameTo(new File(file.getPath() + ".broken-" + System.currentTimeMillis()));
            Log.e(TAG, "texts.json could not be read (" + e.getClass().getSimpleName() + "); set aside: " + kept);
            Toast.makeText(context, R.string.broken, Toast.LENGTH_LONG).show();
            return new Texts();
        }
    }

    /** @return false when the phone could not write it, for example with no space left; the old file stays. */
    boolean write(Texts texts) {
        AtomicFile target = new AtomicFile(file);
        FileOutputStream out = null;
        try {
            byte[] json = texts.json().getBytes(StandardCharsets.UTF_8);
            out = target.startWrite();
            out.write(json);
            target.finishWrite(out);
            return true;
        } catch (IOException | JSONException e) {
            if (out != null) target.failWrite(out);
            Log.e(TAG, "texts.json could not be written (" + e.getClass().getSimpleName() + ")");
            return false;
        }
    }
}
