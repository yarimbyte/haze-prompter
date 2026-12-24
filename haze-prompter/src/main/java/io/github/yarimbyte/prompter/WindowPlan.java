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

    private WindowPlan() {}

    /** The first place: against the camera, clear of its cutout ({@code cutout} pixels from the phone's top edge). */
    static Place first(Hold hold, int screenWidth, int screenHeight, int cutout) {
        if (hold == Hold.UPRIGHT) return new Place(0.08f, (float) cutout / screenHeight, 0.84f, 0.30f);
        // The camera is halfway down the short edge: the lines being read (the window's top) start level with it.
        return new Place((float) cutout / screenWidth, 0.38f, 0.36f, 0.56f);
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

    /** The whole window on the screen, not smaller than its controls need. */
    static Box fit(Box box, int screenWidth, int screenHeight, int minWidth, int minHeight) {
        int width = Math.min(screenWidth, Math.max(minWidth, box.width));
        int height = Math.min(screenHeight, Math.max(minHeight, box.height));
        int x = Math.max(0, Math.min(screenWidth - width, box.x));
        int y = Math.max(0, Math.min(screenHeight - height, box.y));
        return new Box(x, y, width, height);
    }
}
