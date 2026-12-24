package io.github.yarimbyte.prompter.app;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.JSONException;

/** Keeps the texts in one file of the app's own folder. Main thread only: the file is small and has one writer. */
final class TextStore {

    private static final String TAG = "Prompter";

    private final File file;

    TextStore(Context context) {
        file = new File(context.getFilesDir(), "texts.json");
    }

    Texts read() {
        try {
            return Texts.parse(new String(new AtomicFile(file).readFully(), StandardCharsets.UTF_8));
        } catch (FileNotFoundException e) {
            return new Texts();
        } catch (IOException | JSONException e) {
            // The next save would write over it; set aside, it can still be recovered.
            boolean kept = file.renameTo(new File(file.getPath() + ".broken"));
            Log.e(TAG, "texts.json could not be read; set aside: " + kept, e);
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
            Log.e(TAG, "texts.json could not be written", e);
            return false;
        }
    }
}
