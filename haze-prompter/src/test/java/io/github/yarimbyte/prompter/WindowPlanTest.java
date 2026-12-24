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
    public void theFirstPlaceLeavesTheCameraAppsTopButtonsFree() {
        // Galaxy S26 Ultra: the row with the flash and the resolution ends at 7.9% of the screen.
        int buttons = Math.round(LONG * 0.079f);
        assertTrue(first(WindowPlan.Hold.UPRIGHT).y > buttons);
        assertTrue(first(WindowPlan.Hold.TOP_LEFT).x > buttons);
        WindowPlan.Box right = first(WindowPlan.Hold.TOP_RIGHT);
        assertTrue(right.x + right.width < LONG - buttons);
    }

    @Test
    public void aDeeperCutoutPushesTheFirstPlaceFurther() {
        WindowPlan.Place place = WindowPlan.first(WindowPlan.Hold.UPRIGHT, SHORT, LONG, 500);
        assertEquals(500, WindowPlan.box(place, WindowPlan.Hold.UPRIGHT, SHORT, LONG, 700, 500).y);
    }

    @Test
    public void everyCornerPullsItsOwnTwoEdgesAndTheOthersStay() {
        WindowPlan.Box from = new WindowPlan.Box(200, 400, 1000, 900);
        assertBox(150, 300, 1050, 1000, WindowPlan.resize(from, WindowPlan.Corner.TOP_LEFT, -50, -100, SHORT, LONG, 700, 500));
        assertBox(200, 300, 1100, 1000, WindowPlan.resize(from, WindowPlan.Corner.TOP_RIGHT, 100, -100, SHORT, LONG, 700, 500));
        assertBox(150, 400, 1050, 1000, WindowPlan.resize(from, WindowPlan.Corner.BOTTOM_LEFT, -50, 100, SHORT, LONG, 700, 500));
        assertBox(200, 400, 1100, 1000, WindowPlan.resize(from, WindowPlan.Corner.BOTTOM_RIGHT, 100, 100, SHORT, LONG, 700, 500));
    }

    @Test
    public void aCornerStopsAtTheScreensEdgeAndAtTheSmallestSize() {
        WindowPlan.Box from = new WindowPlan.Box(200, 400, 1000, 900);
        assertBox(0, 0, 1200, 1300, WindowPlan.resize(from, WindowPlan.Corner.TOP_LEFT, -9000, -9000, SHORT, LONG, 700, 500));
        assertBox(200, 400, SHORT - 200, LONG - 400, WindowPlan.resize(from, WindowPlan.Corner.BOTTOM_RIGHT, 9000, 9000, SHORT, LONG, 700, 500));
        assertBox(500, 800, 700, 500, WindowPlan.resize(from, WindowPlan.Corner.TOP_LEFT, 9000, 9000, SHORT, LONG, 700, 500));
        assertBox(200, 400, 700, 500, WindowPlan.resize(from, WindowPlan.Corner.BOTTOM_RIGHT, -9000, -9000, SHORT, LONG, 700, 500));
    }

    private static void assertBox(int x, int y, int width, int height, WindowPlan.Box box) {
        assertEquals(x + "," + y + " " + width + "x" + height, box.x + "," + box.y + " " + box.width + "x" + box.height);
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
