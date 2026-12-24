package io.github.yarimbyte.prompter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class WindowPlanTest {

    private static final int LONG = 3120;
    private static final int SHORT = 1440;

    private static WindowPlan.Box first(WindowPlan.Hold hold) {
        int width = hold == WindowPlan.Hold.UPRIGHT ? SHORT : LONG;
        int height = hold == WindowPlan.Hold.UPRIGHT ? LONG : SHORT;
        return WindowPlan.box(WindowPlan.first(hold, width, height, 120), hold, width, height, 700, 500);
    }

    @Test
    public void theFirstPlaceTouchesTheCameraWithoutHidingUnderIt() {
        assertEquals(120, first(WindowPlan.Hold.UPRIGHT).y);
        assertEquals(120, first(WindowPlan.Hold.TOP_LEFT).x);
        WindowPlan.Box right = first(WindowPlan.Hold.TOP_RIGHT);
        assertEquals(LONG - 120, right.x + right.width);
    }

    @Test
    public void aKeptPlaceComesBackAndMirrorsWhenThePhoneIsTurnedOver() {
        WindowPlan.Box box = new WindowPlan.Box(200, 300, 1000, 700);
        WindowPlan.Place kept = WindowPlan.place(box, WindowPlan.Hold.TOP_LEFT, LONG, SHORT);
        WindowPlan.Box same = WindowPlan.box(kept, WindowPlan.Hold.TOP_LEFT, LONG, SHORT, 700, 500);
        assertEquals(200, same.x);
        assertEquals(300, same.y);
        assertEquals(1000, same.width);
        assertEquals(700, same.height);
        assertEquals(LONG - 1200, WindowPlan.box(kept, WindowPlan.Hold.TOP_RIGHT, LONG, SHORT, 700, 500).x);
    }

    @Test
    public void theWindowStaysOnTheScreenAndLargeEnoughForItsControls() {
        WindowPlan.Box box = WindowPlan.fit(new WindowPlan.Box(-50, 5000, 10, 10), SHORT, LONG, 700, 500);
        assertEquals(0, box.x);
        assertEquals(700, box.width);
        assertTrue(box.y + box.height <= LONG);
    }
}
