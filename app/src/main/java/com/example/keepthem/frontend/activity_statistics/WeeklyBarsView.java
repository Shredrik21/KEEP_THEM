package com.example.keepthem.frontend.activity_statistics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

import java.util.List;

/**
 * Column chart of interactions per week, oldest on the left. The current week is painted with the
 * brand gradient hot_orange → neon_pink, earlier weeks in brand_violet; an empty week is a stub.
 */
public class WeeklyBarsView extends View {
    private static final float BAR_RADIUS_DP = 6f;
    private static final float GAP_DP = 8f;
    private static final float MIN_BAR_DP = 4f;
    private static final float LABEL_SP = 12f;

    /** Share of the reveal by which the last bar starts after the first. */
    private static final float STAGGER = 0.35f;

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Reveal reveal = new Reveal(this);
    private final float density;
    private List<Integer> weekly = List.of();
    private final String firstLabel;
    private final String lastLabel;

    public WeeklyBarsView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        labelPaint.setColor(ContextCompat.getColor(context, R.color.secondary_text));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(LABEL_SP * getResources().getDisplayMetrics().scaledDensity);
        firstLabel = context.getString(R.string.stats_weeks_first);
        lastLabel = context.getString(R.string.stats_weeks_last);
    }

    public void setWeekly(List<Integer> weekly) {
        this.weekly = weekly;
        reveal.onData(!weekly.isEmpty());
        invalidate();
    }

    /** The page is on screen: the bars grow up from the axis, oldest first. */
    public void playIn() {
        reveal.play();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = weekly.size();
        if (n == 0) return;
        int max = 1;
        for (int value : weekly) max = Math.max(max, value);
        float labelHeight = labelPaint.getTextSize() + 4 * density;
        float chartTop = labelHeight;
        float bottom = getHeight() - labelPaint.getTextSize() - 8 * density;
        float chartHeight = bottom - chartTop;
        float gap = GAP_DP * density;
        float barWidth = (getWidth() - gap * (n - 1)) / n;
        float radius = BAR_RADIUS_DP * density;
        for (int i = 0; i < n; i++) {
            int value = weekly.get(i);
            float grown = grown(i, n);
            if (grown <= 0f) continue;
            float height = grown * Math.max(MIN_BAR_DP * density, chartHeight * value / max);
            float left = i * (barWidth + gap);
            rect.set(left, bottom - height, left + barWidth, bottom);
            paintBar(n - 1 - i, value == 0);
            canvas.drawRoundRect(rect, radius, radius, barPaint);
            if (value > 0 && grown >= 1f) {
                canvas.drawText(
                        String.valueOf(value), rect.centerX(), rect.top - 4 * density, labelPaint);
            }
        }
        float axisY = getHeight() - 4 * density;
        labelPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(firstLabel, 0, axisY, labelPaint);
        labelPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(lastLabel, getWidth(), axisY, labelPaint);
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    /** 0..1: how far bar {@code i} of {@code n} has grown; each starts a beat after the last. */
    private float grown(int i, int n) {
        float step = STAGGER / Math.max(1, n - 1);
        float local = (reveal.progress() - i * step) / (1f - STAGGER);
        return Math.max(0f, Math.min(1f, local));
    }

    /** Bars take the status scale by age: this week hot_orange, last week neon_pink, then cooler. */
    private void paintBar(int weeksAgo, boolean empty) {
        barPaint.setShader(null);
        barPaint.setAlpha(255);
        int color;
        if (empty) color = R.color.inactive_gray;
        else if (weeksAgo == 0) color = R.color.hot_orange;
        else if (weeksAgo == 1) color = R.color.neon_pink;
        else if (weeksAgo <= 3) color = R.color.brand_violet;
        else color = R.color.cold_blue;
        barPaint.setColor(ContextCompat.getColor(getContext(), color));
    }
}
