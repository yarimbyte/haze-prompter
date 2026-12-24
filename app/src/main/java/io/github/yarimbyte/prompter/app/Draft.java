package io.github.yarimbyte.prompter.app;

import io.github.yarimbyte.prompter.app.Texts.Text;

/**
 * What an editor knows of its text. The same text can be open twice (from the list and from a share), so an editor
 * writes only what was changed in it, and takes over what was changed elsewhere. Pure.
 */
final class Draft {

    enum Return {
        STAY,
        /** Changed elsewhere and not here: show what is kept now. */
        RELOAD,
        /** Deleted elsewhere and not changed here. */
        CLOSE,
    }

    /** As last read or written; an empty body for a text that was never kept. */
    private Text kept;

    Draft(Text kept) {
        this.kept = kept;
    }

    boolean changed(String title, String body) {
        return !kept.title.equals(title) || !kept.body.equals(body);
    }

    void kept(Text text) {
        kept = text;
    }

    /** What to do when the editor comes back to the front; {@code stored} is null when the text is not kept. */
    Return returned(Text stored, String title, String body) {
        if (changed(title, body)) return Return.STAY;
        if (stored == null) return kept.body.isEmpty() ? Return.STAY : Return.CLOSE;
        return changed(stored.title, stored.body) ? Return.RELOAD : Return.STAY;
    }
}
