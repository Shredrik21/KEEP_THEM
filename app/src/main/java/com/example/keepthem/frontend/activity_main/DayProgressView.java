package com.example.keepthem.frontend.activity_main;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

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
 */
public class DayProgressView extends View {
    static final int MAX_SEGMENTS = 7;

    private static final float BAR_DP = 6f;
    private static final float GAP_DP = 5f;
    private static final float GLOW_ROOM_DP = 6f;
    private static final float GLOW_BLUR_DP = 5f;
    private static final float GLOW_ALPHA = 0.7f;

    private final Paint idle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lit = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();
    private final float density;
    private int done;
    private int goal;

    public DayProgressView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        int orange = ContextCompat.getColor(context, R.color.hot_orange);
        idle.setColor(ContextCompat.getColor(context, R.color.segment_idle));
        lit.setColor(orange);
        glow.setColor(StatusTheme.withAlpha(orange, GLOW_ALPHA));
        glow.setMaskFilter(new BlurMaskFilter(GLOW_BLUR_DP * density, BlurMaskFilter.Blur.NORMAL));
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    /** {@code done} of {@code goal} talks; done is clamped to the goal. */
    public void setProgress(int done, int goal) {
        this.goal = Math.max(0, goal);
        this.done = Math.max(0, Math.min(done, this.goal));
        setContentDescription(
                getContext().getString(R.string.w_day_progress_description, this.done, this.goal));
        invalidate();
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
        float room = GLOW_ROOM_DP * density;
        float height = BAR_DP * density;
        float radius = height / 2f;
        float top = (getHeight() - height) / 2f;
        float left = room;
        float width = getWidth() - 2 * room;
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
            if (i < done) {
                canvas.drawRoundRect(bar, radius, radius, glow);
                canvas.drawRoundRect(bar, radius, radius, lit);
            } else {
                canvas.drawRoundRect(bar, radius, radius, idle);
            }
        }
    }
}
