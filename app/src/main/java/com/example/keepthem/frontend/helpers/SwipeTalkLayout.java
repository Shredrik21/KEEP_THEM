package com.example.keepthem.frontend.helpers;

import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

/**
 * Swipe right to mark a talk (spec motion-home-contacts, items 3 and 6). The first child is the
 * strip under the row (the action gradient with "✓ Поговорили"), the last child is the row itself.
 * Dragging right moves the row up to {@link #MAX_DRAG_DP} and shows the strip in proportion to the
 * way to the {@link #THRESHOLD_DP} threshold; on release the row springs back and, past the
 * threshold, {@link Listener#onSwiped()} runs: the same action as the row's "we talked" button.
 *
 * <p>The layout claims the gesture at once on touch down, so the pager does not page while a row is
 * dragged; it gives it back as soon as the finger moves up, down or left first.
 */
public class SwipeTalkLayout extends FrameLayout {
    public static final float THRESHOLD_DP = 90f;

    private static final float MAX_DRAG_DP = 160f;
    private static final float HINT_DP = 36f;
    private static final float HINT_STRIP_ALPHA = 0.9f;
    private static final long BACK_MS = 250L;
    private static final long HINT_MS = 700L;

    /** Runs when a drag is let go past the threshold. */
    public interface Listener {
        void onSwiped();
    }

    private final int touchSlop;
    private final float density;
    @Nullable private Listener listener;
    private float downX;
    private float downY;
    private boolean dragging;
    private boolean decided;
    @Nullable private ValueAnimator settling;

    public SwipeTalkLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        density = getResources().getDisplayMetrics().density;
    }

    /** Null switches the gesture off (a row with nothing to mark). */
    public void setListener(@Nullable Listener listener) {
        this.listener = listener;
        if (listener == null) settle(0f, 0L);
    }

    /**
     * First visit of the session: the row moves {@link #HINT_DP} right and back once while the
     * strip shows through ({@link #HINT_MS}, after {@code delayMs}).
     */
    public void hint(long delayMs) {
        if (!ValueAnimator.areAnimatorsEnabled() || listener == null) return;
        View row = row();
        View strip = strip();
        if (row == null || strip == null) return;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setStartDelay(delayMs);
        animator.setDuration(HINT_MS);
        animator.addUpdateListener(
                a -> {
                    float wave = (float) Math.sin(Math.PI * a.getAnimatedFraction());
                    row.setTranslationX(HINT_DP * density * wave);
                    strip.setAlpha(HINT_STRIP_ALPHA * wave);
                });
        start(animator);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (listener == null) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                begin(event);
                return false;
            case MotionEvent.ACTION_MOVE:
                return decide(event);
            default:
                return dragging;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (listener == null) return super.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                begin(event);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (decide(event)) drag(event.getX() - downX);
                return !decided || dragging;
            case MotionEvent.ACTION_UP:
                release(event.getX() - downX);
                return true;
            case MotionEvent.ACTION_CANCEL:
                release(0f);
                return true;
            default:
                return true;
        }
    }

    private void begin(MotionEvent event) {
        downX = event.getX();
        downY = event.getY();
        dragging = false;
        decided = false;
        claim(true);
    }

    /** True once the finger has gone right far enough; any other first move gives the touch up. */
    private boolean decide(MotionEvent event) {
        if (dragging) return true;
        if (decided) return false;
        float dx = event.getX() - downX;
        float dy = event.getY() - downY;
        if (Math.abs(dx) < touchSlop && Math.abs(dy) < touchSlop) return false;
        decided = true;
        if (dx > Math.abs(dy)) {
            dragging = true;
            downX += touchSlop;
            if (settling != null) settling.cancel();
            return true;
        }
        claim(false);
        return false;
    }

    private void drag(float dx) {
        View row = row();
        View strip = strip();
        if (row == null || strip == null) return;
        float x = Math.max(0f, Math.min(MAX_DRAG_DP * density, dx));
        row.setTranslationX(x);
        strip.setAlpha(Math.min(1f, x / (THRESHOLD_DP * density)));
    }

    private void release(float dx) {
        boolean swiped = dragging && dx >= THRESHOLD_DP * density;
        dragging = false;
        decided = false;
        claim(false);
        settle(0f, BACK_MS);
        if (swiped && listener != null) listener.onSwiped();
    }

    private void settle(float to, long durationMs) {
        View row = row();
        View strip = strip();
        if (row == null || strip == null) return;
        if (durationMs == 0L || !ValueAnimator.areAnimatorsEnabled()) {
            if (settling != null) settling.cancel();
            row.setTranslationX(to);
            strip.setAlpha(0f);
            return;
        }
        float fromX = row.getTranslationX();
        float fromAlpha = strip.getAlpha();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(durationMs);
        animator.setInterpolator(new PathInterpolator(0.2f, 0.8f, 0.2f, 1f));
        animator.addUpdateListener(
                a -> {
                    float t = (float) a.getAnimatedValue();
                    row.setTranslationX(fromX + (to - fromX) * t);
                    strip.setAlpha(fromAlpha * (1f - t));
                });
        start(animator);
    }

    private void start(ValueAnimator animator) {
        if (settling != null) settling.cancel();
        settling = animator;
        animator.start();
    }

    private void claim(boolean claim) {
        ViewParent parent = getParent();
        if (parent != null) parent.requestDisallowInterceptTouchEvent(claim);
    }

    @Nullable
    private View strip() {
        return getChildCount() > 1 ? getChildAt(0) : null;
    }

    @Nullable
    private View row() {
        return getChildCount() > 1 ? getChildAt(getChildCount() - 1) : null;
    }

    @Override
    protected void onDetachedFromWindow() {
        if (settling != null) settling.cancel();
        settling = null;
        super.onDetachedFromWindow();
    }
}
