package io.github.yarimbyte.prompter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.text.LineBreaker;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * The moving script. Drawn by hand instead of a scrolling TextView: whole-pixel scrolling visibly stutters at reading
 * speed, a canvas moves by parts of a pixel. A tap starts and stops it, a finger moves it by hand. Nothing is drawn
 * behind the words, the camera's picture stays whole: a black outline and shadow keep them readable over any of it.
 */
public final class ScriptView extends View {

    interface Listener {
        /** The script was tapped. */
        void onTap();

        /** The last line reached the top, or nobody can see the script any more: it must not run on. */
        void onEnd();
    }

    /** The outline's width as a part of the text size; half of it lies under the letter itself. */
    private static final float OUTLINE = 0.16f;
    private static final float SHADOW = 0.12f;

    private final TextPaint paint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
    private final int touchSlop;
    private final Choreographer.FrameCallback frame = this::onFrame;

    private Listener listener;
    private String text = "";
    private int words;
    private int speed = ScrollPlan.DEFAULT_SPEED;
    private StaticLayout layout;
    private float offset;
    /** The character being read. Only reading moves it, never a new layout: each layout would round it back to its line's start. */
    private int anchor;
    private boolean moved;
    private boolean running;
    private long lastFrame;

    private float downY;
    private float lastY;
    private boolean dragging;

    public ScriptView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setVerticalFadingEdgeEnabled(true);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    void listen(Listener listener) {
        this.listener = listener;
    }

    void show(Script script) {
        stop();
        text = script.text();
        words = script.words();
        layout = null;
        anchor = 0;
        build();
    }

    void speed(int wordsPerMinute) {
        speed = wordsPerMinute;
    }

    void textSp(int sp) {
        paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics()));
        build();
    }

    /** The controls cover the bottom {@code height} pixels: the text fades out above them. */
    void covered(int height) {
        setPadding(getPaddingLeft(), getPaddingTop(), getPaddingRight(), height);
        invalidate();
    }

    boolean atStart() {
        return offset <= 0;
    }

    boolean atEnd() {
        return layout != null && offset >= end();
    }

    void toStart() {
        moveTo(0);
    }

    private void moveTo(float to) {
        offset = to;
        moved = true;
        invalidate();
    }

    void start() {
        if (running) return;
        running = true;
        lastFrame = 0;
        Choreographer.getInstance().postFrameCallback(frame);
    }

    void stop() {
        running = false;
        Choreographer.getInstance().removeFrameCallback(frame);
    }

    private void onFrame(long now) {
        if (!running) return;
        if (layout != null && lastFrame != 0 && !dragging) {
            moveTo(ScrollPlan.advance(offset, end(), layout.getHeight(), words, speed, now - lastFrame));
            if (atEnd()) {
                stop();
                if (listener != null) listener.onEnd();
                return;
            }
        }
        lastFrame = now;
        Choreographer.getInstance().postFrameCallback(frame);
    }

    /** The script ends with its last line at the top, where the eyes are. */
    private float end() {
        return layout.getLineTop(layout.getLineCount() - 1);
    }

    /** Lays the text out for the width and size of now, with the character being read on the top line. */
    private void build() {
        int width = getWidth() - getPaddingLeft() - getPaddingRight();
        if (width <= 0 || paint.getTextSize() <= 0) return;
        if (layout != null && moved) anchor = layout.getLineStart(layout.getLineForVertical((int) offset));
        moved = false;
        layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0, 1.25f)
            // Every line reaches both edges, so the eyes find its ends at the same place.
            .setJustificationMode(LineBreaker.JUSTIFICATION_MODE_INTER_WORD)
            .build();
        offset = ScrollPlan.clamp(layout.getLineTop(layout.getLineForOffset(anchor)), end());
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        if (width != oldWidth) build();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (layout == null) return;
        canvas.save();
        canvas.clipRect(0, getPaddingTop(), getWidth(), getHeight() - getPaddingBottom());
        canvas.translate(getPaddingLeft(), getPaddingTop() - offset);
        float size = paint.getTextSize();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(size * OUTLINE);
        paint.setColor(Color.BLACK);
        paint.setShadowLayer(size * SHADOW, 0, size * SHADOW / 2, Color.BLACK);
        layout.draw(canvas);
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        layout.draw(canvas);
        canvas.restore();
    }

    /** Only what has scrolled away fades: a line standing right at the top is the next one to read. */
    @Override
    protected float getTopFadingEdgeStrength() {
        if (layout == null) return 0;
        float gone = offset - layout.getLineTop(layout.getLineForVertical((int) offset));
        return Math.min(1, gone / getVerticalFadingEdgeLength());
    }

    @Override
    protected float getBottomFadingEdgeStrength() {
        return atEnd() ? 0 : 1;
    }

    @SuppressLint("ClickableViewAccessibility") // performClick is called for the tap.
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downY = lastY = event.getY();
                dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.abs(event.getY() - downY) > touchSlop) {
                    dragging = true;
                    lastY = event.getY();
                }
                if (dragging && layout != null) {
                    moveTo(ScrollPlan.clamp(offset - (event.getY() - lastY), end()));
                    lastY = event.getY();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (!dragging) performClick();
                dragging = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        if (listener != null) listener.onTap();
        return true;
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != VISIBLE && running && listener != null) listener.onEnd();
    }

    @Override
    public void onScreenStateChanged(int state) {
        super.onScreenStateChanged(state);
        if (state == SCREEN_STATE_OFF && running && listener != null) listener.onEnd();
    }

    @Override
    protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }
}
