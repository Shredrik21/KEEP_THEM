package com.example.keepthem.frontend.activity_main;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.frontend.helpers.StatusTheme;

/**
 * Day bar of Home (redesign W): one 6dp segment per talk of today's goal, 5dp apart; done ones are
 * hot_orange with a soft glow, the rest segment_idle. Above {@link #MAX_SEGMENTS} it is one
 * continuous bar filled done/goal. Nothing is drawn while the goal is 0.
 *
 * <p>The glow needs room: bars are inset by {@link #GLOW_ROOM_DP} on every side, so the layout
 * gives the view negative side margins of the same size. The view is small and changes rarely, so
 * its software layer blurs on draw.
 *
 * <p>When one more talk is done, the new segment fills from the left and its glow grows in, instead
 * of switching on at once.
 */
public class DayProgressView extends View {
    static final int MAX_SEGMENTS = 7;

    private static final float BAR_DP = 6f;
    private static final float GAP_DP = 5f;
    private static final float GLOW_ROOM_DP = 6f;
    private static final float GLOW_BLUR_DP = 5f;
    private static final float GLOW_ALPHA = 0.7f;
    private static final long FILL_MS = 550L;
    private static final long REVEAL_MS = 500L;
    private static final int ALPHA_MAX = 255;

    private final Paint idle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lit = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();
    private final float density;
    private int done;
    private int goal;

    /** 0..1 fill of the segment of the latest talk; 1 when nothing is filling. */
    private float fill = 1f;

    private int glowAlpha;
    @Nullable private ValueAnimator filling;

    /** 0..1: how far from the left the lit bars show on a page entrance; 1 at rest. */
    private float reveal = 1f;

    @Nullable private ValueAnimator revealing;

    public DayProgressView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        int orange = ContextCompat.getColor(context, R.color.hot_orange);
        idle.setColor(ContextCompat.getColor(context, R.color.segment_idle));
        lit.setColor(orange);
        glow.setColor(StatusTheme.withAlpha(orange, GLOW_ALPHA));
        glowAlpha = glow.getAlpha();
        glow.setMaskFilter(new BlurMaskFilter(GLOW_BLUR_DP * density, BlurMaskFilter.Blur.NORMAL));
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    /** {@code done} of {@code goal} talks; done is clamped to the goal. */
    public void setProgress(int done, int goal) {
        int newGoal = Math.max(0, goal);
        int newDone = Math.max(0, Math.min(done, newGoal));
        boolean oneMore = newGoal == this.goal && newDone == this.done + 1;
        boolean same = newGoal == this.goal && newDone == this.done;
        this.goal = newGoal;
        this.done = newDone;
        if (oneMore && isAttachedToWindow() && ValueAnimator.areAnimatorsEnabled()) {
            fillIn();
        } else if (!same) {
            // A re-render with the same numbers lets a running fill finish.
            stopFill();
        }
        setContentDescription(
                getContext().getString(R.string.w_day_progress_description, this.done, this.goal));
        invalidate();
    }

    /**
     * Page entrance (spec motion-home-contacts): after {@code delayMs} the lit bars fill in from
     * the left over {@link #REVEAL_MS}; the idle track is there from the start.
     */
    public void playIn(long delayMs) {
        stopReveal();
        if (!ValueAnimator.areAnimatorsEnabled() || done == 0) return;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setStartDelay(delayMs);
        animator.setDuration(REVEAL_MS);
        animator.setInterpolator(new PathInterpolator(0.2f, 0.8f, 0.2f, 1f));
        animator.addUpdateListener(
                a -> {
                    reveal = (float) a.getAnimatedValue();
                    invalidate();
                });
        revealing = animator;
        reveal = 0f;
        invalidate();
        animator.start();
    }

    private void stopReveal() {
        ValueAnimator running = revealing;
        revealing = null;
        reveal = 1f;
        if (running != null) running.cancel();
    }

    private void fillIn() {
        stopFill();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(FILL_MS);
        animator.setInterpolator(new PathInterpolator(0.3f, 0f, 0.1f, 1f));
        animator.addUpdateListener(
                a -> {
                    fill = (float) a.getAnimatedValue();
                    invalidate();
                });
        filling = animator;
        fill = 0f;
        animator.start();
    }

    private void stopFill() {
        ValueAnimator running = filling;
        filling = null;
        fill = 1f;
        if (running != null) running.cancel();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopFill();
        stopReveal();
        super.onDetachedFromWindow();
    }

    /** Segments to draw: one per talk, or a single bar above {@link #MAX_SEGMENTS}. */
    static int segments(int goal) {
        if (goal <= 0) return 0;
        return goal > MAX_SEGMENTS ? 1 : goal;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = Math.round((BAR_DP + 2 * GLOW_ROOM_DP) * density);
        setMeasuredDimension(
                getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec),
                resolveSize(height, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int count = segments(goal);
        if (count == 0) return;
        if (reveal >= 1f) {
            drawBars(canvas, count, false);
            return;
        }
        // Entrance: the idle track whole, the lit bars only left of the reveal edge.
        drawBars(canvas, count, true);
        float room = GLOW_ROOM_DP * density;
        canvas.save();
        canvas.clipRect(0f, 0f, room + (getWidth() - 2 * room) * reveal, getHeight());
        drawBars(canvas, count, false);
        canvas.restore();
    }

    private void drawBars(Canvas canvas, int count, boolean idleOnly) {
        float room = GLOW_ROOM_DP * density;
        float height = BAR_DP * density;
        float radius = height / 2f;
        float top = (getHeight() - height) / 2f;
        float left = room;
        float width = getWidth() - 2 * room;
        if (idleOnly) {
            float gap = count == 1 ? 0f : GAP_DP * density;
            float segment = (width - gap * (count - 1)) / count;
            for (int i = 0; i < count; i++) {
                float x = left + i * (segment + gap);
                bar.set(x, top, x + segment, top + height);
                canvas.drawRoundRect(bar, radius, radius, idle);
            }
            return;
        }
        if (count == 1 && goal > MAX_SEGMENTS) {
            bar.set(left, top, left + width, top + height);
            canvas.drawRoundRect(bar, radius, radius, idle);
            if (done == 0) return;
            bar.right = left + Math.max(height, width * done / goal);
            canvas.drawRoundRect(bar, radius, radius, glow);
            canvas.drawRoundRect(bar, radius, radius, lit);
            return;
        }
        float gap = GAP_DP * density;
        float segment = (width - gap * (count - 1)) / count;
        for (int i = 0; i < count; i++) {
            float x = left + i * (segment + gap);
            bar.set(x, top, x + segment, top + height);
            if (i < done - 1 || i == done - 1 && fill >= 1f) {
                canvas.drawRoundRect(bar, radius, radius, glow);
                canvas.drawRoundRect(bar, radius, radius, lit);
            } else if (i == done - 1) {
                drawFilling(canvas, radius);
            } else {
                canvas.drawRoundRect(bar, radius, radius, idle);
            }
        }
    }

    /** The latest segment: idle under it, the lit part grows from a round dot to the full bar. */
    private void drawFilling(Canvas canvas, float radius) {
        canvas.drawRoundRect(bar, radius, radius, idle);
        bar.right = bar.left + Math.max(2 * radius, bar.width() * fill);
        glow.setAlpha(Math.round(glowAlpha * fill));
        canvas.drawRoundRect(bar, radius, radius, glow);
        glow.setAlpha(glowAlpha);
        lit.setAlpha(Math.round(ALPHA_MAX * Math.min(1f, fill * 3f)));
        canvas.drawRoundRect(bar, radius, radius, lit);
        lit.setAlpha(ALPHA_MAX);
    }
}
