package io.github.yarimbyte.prompter;

/**
 * Whether the camera app is recording. The phone repeats its notice whenever any recording on it changes; only a real
 * start or end moves the script. Pure.
 */
final class Take {

    enum Change {
        NONE,
        STARTED,
        ENDED,
    }

    private boolean recording;

    Take(boolean recording) {
        this.recording = recording;
    }

    Change now(boolean recording) {
        if (this.recording == recording) return Change.NONE;
        this.recording = recording;
        return recording ? Change.STARTED : Change.ENDED;
    }
}
