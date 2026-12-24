package io.github.yarimbyte.prompter;

/**
 * Where the prompter's window stands. It is kept as fractions of the screen, once upright and once on its side, and
 * the side view is kept as if the phone's top were on the left: turned the other way the window mirrors, so it stays
 * beside the front camera. Pure.
 */
final class WindowPlan {

    /** How the phone is held; {@link #TOP_LEFT} and {@link #TOP_RIGHT} say where its top (the front camera) is. */
    enum Hold {
        UPRIGHT,
        TOP_LEFT,
        TOP_RIGHT,
    }

    /** The corner under the finger while the window is resized. */
    enum Corner {
        TOP_LEFT(true, true),
        TOP_RIGHT(false, true),
        BOTTOM_LEFT(true, false),
        BOTTOM_RIGHT(false, false);

        final boolean left;
        final boolean top;

        Corner(boolean left, boolean top) {
            this.left = left;
            this.top = top;
        }
    }

    /** Fractions of the screen, as stored. */
    static final class Place {
        final float x;
        final float y;
        final float width;
        final float height;

        Place(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    /** Pixels on the screen. */
    static final class Box {
        final int x;
        final int y;
        final int width;
        final int height;

        Box(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    /**
     * The part of the screen's long side, from the camera's end, where a camera app keeps its flash and resolution
     * buttons: 7.9% in Samsung's (Galaxy S26 Ultra), and a little air.
     */
    private static final float CAMERA_BUTTONS = 0.085f;

    private WindowPlan() {}

    /** The first place: near the camera, clear of its cutout ({@code cutout} pixels from the phone's top edge) and of the camera app's buttons. */
    static Place first(Hold hold, int screenWidth, int screenHeight, int cutout) {
        if (hold == Hold.UPRIGHT) return new Place(0.08f, Math.max(CAMERA_BUTTONS, (float) cutout / screenHeight), 0.84f, 0.30f);
        // The camera is halfway down the short edge: the lines being read (the window's top) start level with it.
        return new Place(Math.max(CAMERA_BUTTONS, (float) cutout / screenWidth), 0.38f, 0.36f, 0.56f);
    }

    static Box box(Place place, Hold hold, int screenWidth, int screenHeight, int minWidth, int minHeight) {
        int width = Math.round(place.width * screenWidth);
        int height = Math.round(place.height * screenHeight);
        int x = Math.round(place.x * screenWidth);
        if (hold == Hold.TOP_RIGHT) x = screenWidth - x - width;
        return fit(new Box(x, Math.round(place.y * screenHeight), width, height), screenWidth, screenHeight, minWidth, minHeight);
    }

    static Place place(Box box, Hold hold, int screenWidth, int screenHeight) {
        int x = hold == Hold.TOP_RIGHT ? screenWidth - box.x - box.width : box.x;
        return new Place((float) x / screenWidth, (float) box.y / screenHeight, (float) box.width / screenWidth, (float) box.height / screenHeight);
    }

    /** {@code from}, a box that fits, with one corner pulled by the finger; the opposite corner stays where it is. */
    static Box resize(Box from, Corner corner, int dx, int dy, int screenWidth, int screenHeight, int minWidth, int minHeight) {
        int left = from.x;
        int top = from.y;
        int right = from.x + from.width;
        int bottom = from.y + from.height;
        if (corner.left) left = Math.max(0, Math.min(right - minWidth, left + dx));
        else right = Math.min(screenWidth, Math.max(left + minWidth, right + dx));
        if (corner.top) top = Math.max(0, Math.min(bottom - minHeight, top + dy));
        else bottom = Math.min(screenHeight, Math.max(top + minHeight, bottom + dy));
        return new Box(left, top, right - left, bottom - top);
    }

    /** The whole window on the screen, not smaller than its controls need. */
    static Box fit(Box box, int screenWidth, int screenHeight, int minWidth, int minHeight) {
        int width = Math.min(screenWidth, Math.max(minWidth, box.width));
        int height = Math.min(screenHeight, Math.max(minHeight, box.height));
        int x = Math.max(0, Math.min(screenWidth - width, box.x));
        int y = Math.max(0, Math.min(screenHeight - height, box.y));
        return new Box(x, y, width, height);
    }
}
