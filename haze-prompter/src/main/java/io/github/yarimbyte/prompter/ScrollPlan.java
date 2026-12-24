package io.github.yarimbyte.prompter;

/**
 * How far the script has moved and how fast. The speed is words a minute, not pixels: the same speed reads the same
 * after the text or the window is resized, because the pixels follow from the height the words take. Pure.
 */
final class ScrollPlan {

    static final int DEFAULT_SPEED = 120;
    static final int MIN_SPEED = 50;
    static final int MAX_SPEED = 260;
    static final int SPEED_STEP = 5;

    static final int DEFAULT_TEXT_SP = 28;
    static final int MIN_TEXT_SP = 16;
    static final int MAX_TEXT_SP = 64;
    static final int TEXT_STEP = 2;

    /** A frame that comes later than this (a stalled phone) must not make the script jump. */
    private static final long MAX_FRAME_NANOS = 100_000_000L;

    private ScrollPlan() {}

    static int speed(int wordsPerMinute) {
        return Math.max(MIN_SPEED, Math.min(MAX_SPEED, wordsPerMinute));
    }

    static int textSp(int sp) {
        return Math.max(MIN_TEXT_SP, Math.min(MAX_TEXT_SP, sp));
    }

    /** Words as they are spoken: a run of characters with no letter or digit (a dash, a bullet) is not one. */
    static int words(String text) {
        int words = 0;
        boolean inRun = false;
        boolean counted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                inRun = false;
                continue;
            }
            if (!inRun) {
                inRun = true;
                counted = false;
            }
            if (!counted && Character.isLetterOrDigit(c)) {
                counted = true;
                words++;
            }
        }
        return words;
    }

    static int seconds(int words, int wordsPerMinute) {
        return Math.round(words * 60f / speed(wordsPerMinute));
    }

    /** The offset one frame later, never past {@code end}. */
    static float advance(float offset, float end, int textHeight, int words, int wordsPerMinute, long frameNanos) {
        if (words <= 0) return offset;
        float perSecond = textHeight * (speed(wordsPerMinute) / 60f) / words;
        long nanos = Math.max(0, Math.min(MAX_FRAME_NANOS, frameNanos));
        return clamp(offset + perSecond * nanos / 1_000_000_000f, end);
    }

    static float clamp(float offset, float end) {
        return Math.max(0f, Math.min(Math.max(0f, end), offset));
    }
}
