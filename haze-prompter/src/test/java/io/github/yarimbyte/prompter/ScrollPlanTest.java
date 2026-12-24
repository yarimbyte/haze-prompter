package io.github.yarimbyte.prompter;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ScrollPlanTest {

    private static final long SECOND = 1_000_000_000L;

    private static float after(int seconds, int textHeight, int words, int speed) {
        float offset = 0;
        for (int frame = 0; frame < seconds * 60; frame++) offset = ScrollPlan.advance(offset, textHeight, textHeight, words, speed, SECOND / 60);
        return offset;
    }

    @Test
    public void theWholeTextPassesInTheTimeItsWordsTake() {
        assertEquals(60, ScrollPlan.seconds(120, 120));
        assertEquals(6000f, after(60, 6000, 120, 120), 5f);
        assertEquals(3000f, after(30, 6000, 120, 120), 5f);
    }

    @Test
    public void largerTextMovesFasterSoTheWordsKeepTheirPace() {
        assertEquals(0.5f, after(30, 6000, 120, 120) / 6000, 0.001f);
        assertEquals(0.5f, after(30, 14000, 120, 120) / 14000, 0.001f);
    }

    @Test
    public void aStalledFrameDoesNotJump() {
        float late = ScrollPlan.advance(0, 6000, 6000, 120, 120, 5 * SECOND);
        assertEquals(10f, late, 0.01f);
    }

    @Test
    public void itStopsAtTheLastLineAndNeverBeforeTheFirst() {
        assertEquals(500f, ScrollPlan.advance(499.99f, 500, 6000, 120, 120, SECOND / 10), 0f);
        assertEquals(0f, ScrollPlan.clamp(-40, 500), 0f);
        assertEquals(0f, ScrollPlan.clamp(40, -10), 0f);
    }

    @Test
    public void marksAreNotWords() {
        assertEquals(5, ScrollPlan.words("Merhaba, ben  Tuğrul -\n• bugün 3"));
        assertEquals(0, ScrollPlan.words(" - \n • "));
    }

    @Test
    public void speedAndTextStayInTheirLimits() {
        assertEquals(ScrollPlan.MIN_SPEED, ScrollPlan.speed(0));
        assertEquals(ScrollPlan.MAX_SPEED, ScrollPlan.speed(999));
        assertEquals(ScrollPlan.MIN_TEXT_SP, ScrollPlan.textSp(1));
        assertEquals(ScrollPlan.MAX_TEXT_SP, ScrollPlan.textSp(99));
    }
}
