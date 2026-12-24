package io.github.yarimbyte.prompter;

import java.util.Objects;

/** A text to read aloud, as plain words: line breaks are kept, formatting marks are read as they stand. */
public final class Script {

    private final String text;
    private final int words;

    public Script(String text) {
        this.text = Objects.requireNonNull(text);
        this.words = ScrollPlan.words(text);
    }

    public String text() {
        return text;
    }

    /** Words as they are spoken; a dash or a bullet is not one. 0 means there is nothing to read. */
    public int words() {
        return words;
    }
}
