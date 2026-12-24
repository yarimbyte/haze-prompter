package io.github.yarimbyte.prompter.app;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The texts, the one edited last on top. Pure: {@link TextStore} keeps them on the phone. */
final class Texts {

    static final class Text {
        final String id;
        final String title;
        final String body;

        Text(String id, String title, String body) {
            this.id = id;
            this.title = title;
            this.body = body;
        }

        /** The title, or the first line that has something in it. */
        String name() {
            if (!title.isBlank()) return title.strip();
            for (String line : body.split("\n")) {
                if (!line.isBlank()) return line.strip();
            }
            return "";
        }
    }

    private final List<Text> all = new ArrayList<>();

    static Texts parse(String json) throws JSONException {
        Texts texts = new Texts();
        JSONArray rows = new JSONObject(json).getJSONArray("texts");
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.getJSONObject(i);
            texts.all.add(new Text(row.getString("id"), row.getString("title"), row.getString("body")));
        }
        return texts;
    }

    String json() throws JSONException {
        JSONArray rows = new JSONArray();
        for (Text text : all) {
            rows.put(new JSONObject().put("id", text.id).put("title", text.title).put("body", text.body));
        }
        return new JSONObject().put("texts", rows).toString();
    }

    List<Text> all() {
        return new ArrayList<>(all);
    }

    /** Null when there is none. */
    Text find(String id) {
        for (Text text : all) {
            if (text.id.equals(id)) return text;
        }
        return null;
    }

    /**
     * Puts a new or changed text on top. A text with nothing to read is not taken, so clearing one by mistake keeps
     * what it said; deleting is its own button.
     *
     * @return whether anything changed
     */
    boolean put(Text text) {
        if (text.body.isBlank()) return false;
        Text old = find(text.id);
        if (old != null && old.title.equals(text.title) && old.body.equals(text.body)) return false;
        all.remove(old);
        all.add(0, text);
        return true;
    }

    /** @return whether it was there */
    boolean remove(String id) {
        return all.remove(find(id));
    }
}
