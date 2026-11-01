package com.example.keepthem.frontend.helpers;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

/**
 * Hold to mark a talk (spec motion-home-contacts, chosen by the developer 2026-10-31 instead of the
 * swipe, so horizontal swipes always page). A finger held still on the row for {@link
 * #HOLD_DELAY_MS} starts closing the row's {@link StatusRingView} with a light tick; when the ring
 * closes ({@link StatusRingView#HOLD_MS}) {@link Listener#onHeld()} runs, the same action as the
 * row's "we talked" button, and the rest of the touch is taken from the row, so it does not open.
 * Lifting the finger earlier or moving it more than the touch slop rolls the ring back and leaves
 * the touch to the row and the pager. A plain tap still reaches the row.
 *
 * <p>The layout only watches the touch and never claims it before the ring has closed.
 */
public class HoldTalkLayout extends FrameLayout {
    public static final long HOLD_DELAY_MS = 150L;

    private static final float DEFAULT_RADIUS_DP = 18f;

    /** The action gradient behind a held ring, the same for every status colour. */
    private static final float FILL_ALPHA = 0.14f;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect fillRect = new Rect();
    private final RectF fillBounds = new RectF();
    private final Path clip = new Path();
    @Nullable private View fillTarget;
    private float fillRadius;
    private float fillShaderWidth = -1f;
    private float fill;

    /** The ring closed under the finger. */
    public interface Listener {
        void onHeld();
    }

    private final int touchSlop;
    private final Runnable startHold = this::startHold;
    @Nullable private Listener listener;
    private float downX;
    private float downY;
    private boolean holding;
    private boolean held;

    public HoldTalkLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        fillRadius = DEFAULT_RADIUS_DP * getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
    }

    /** Null switches the hold off. */
    public void setListener(@Nullable Listener listener) {
        this.listener = listener;
        StatusRingView ring = ring(this);
        if (ring != null) ring.setHoldProgressListener(listener == null ? null : this::fill);
        if (listener == null) cancelHold();
    }

    /**
     * The card that fills with the action gradient while the ring closes: {@code target} with
     * corners of {@code radiusDp}; by default the first child with {@link #DEFAULT_RADIUS_DP}.
     */
    public void setFillTarget(View target, float radiusDp) {
        fillTarget = target;
        fillRadius = radiusDp * getResources().getDisplayMetrics().density;
    }

    /** Hold progress 0..1 from the ring: the card fills from the left in step with it. */
    private void fill(float progress) {
        fill = progress;
        invalidate();
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        View target = fillTarget != null ? fillTarget : getChildCount() > 0 ? getChildAt(0) : null;
        if (fill <= 0f || target == null) return;
        fillRect.set(0, 0, target.getWidth(), target.getHeight());
        offsetDescendantRectToMyCoords(target, fillRect);
        fillBounds.set(fillRect);
        if (fillPaint.getShader() == null || fillShaderWidth != fillBounds.width()) {
            fillShaderWidth = fillBounds.width();
            fillPaint.setShader(
                    new LinearGradient(
                            0f,
                            0f,
                            fillShaderWidth,
                            0f,
                            StatusTheme.withAlpha(
                                    ContextCompat.getColor(getContext(), R.color.hot_orange),
                                    FILL_ALPHA),
                            StatusTheme.withAlpha(
                                    ContextCompat.getColor(getContext(), R.color.neon_pink),
                                    FILL_ALPHA),
                            Shader.TileMode.CLAMP));
        }
        canvas.save();
        clip.reset();
        clip.addRoundRect(fillBounds, fillRadius, fillRadius, Path.Direction.CW);
        canvas.clipPath(clip);
        canvas.translate(fillBounds.left, fillBounds.top);
        canvas.drawRect(0f, 0f, fillBounds.width() * fill, fillBounds.height(), fillPaint);
        canvas.restore();
    }

    /** First visit: the ring of this row starts to close by itself and rolls back, once. */
    public void hint(long delayMs) {
        StatusRingView ring = ring(this);
        if (listener != null && ring != null) ring.hintHold(delayMs);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return listener != null && watch(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (listener == null) return super.onTouchEvent(event);
        watch(event);
        // Keep getting the touch where no child takes it, so a hold works there too.
        return true;
    }

    /** Follows the touch; true once the ring has closed, to take the rest from the row. */
    private boolean watch(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                held = false;
                cancelHold();
                postDelayed(startHold, HOLD_DELAY_MS);
                return false;
            case MotionEvent.ACTION_MOVE:
                if (held) return true;
                if (Math.hypot(event.getX() - downX, event.getY() - downY) > touchSlop) {
                    cancelHold();
                }
                return false;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (held) {
                    held = false;
                    return true;
                }
                cancelHold();
                return false;
            default:
                return held;
        }
    }

    private void startHold() {
        StatusRingView ring = ring(this);
        if (ring == null || listener == null) return;
        holding = true;
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        ring.holdClose(this::closed);
    }

    private void closed() {
        holding = false;
        held = true;
        if (listener != null) listener.onHeld();
    }

    private void cancelHold() {
        removeCallbacks(startHold);
        if (!holding) return;
        holding = false;
        StatusRingView ring = ring(this);
        if (ring != null) ring.releaseHold();
    }

    @Nullable
    private static StatusRingView ring(View view) {
        if (view instanceof StatusRingView) return (StatusRingView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            StatusRingView ring = ring(group.getChildAt(i));
            if (ring != null) return ring;
        }
        return null;
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelHold();
        super.onDetachedFromWindow();
    }
}
