package com.example.keepthem.frontend.activity_statistics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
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
    private static final int PAST_ALPHA = 150;

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;
    private List<Integer> weekly = List.of();

    public WeeklyBarsView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        labelPaint.setColor(ContextCompat.getColor(context, R.color.secondary_text));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(LABEL_SP * getResources().getDisplayMetrics().scaledDensity);
    }

    public void setWeekly(List<Integer> weekly) {
        this.weekly = weekly;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = weekly.size();
        if (n == 0) return;
        int max = 1;
        for (int value : weekly) max = Math.max(max, value);
        float labelHeight = labelPaint.getTextSize() + 4 * density;
        float chartTop = labelHeight;
        float chartHeight = getHeight() - chartTop;
        float gap = GAP_DP * density;
        float barWidth = (getWidth() - gap * (n - 1)) / n;
        float radius = BAR_RADIUS_DP * density;
        for (int i = 0; i < n; i++) {
            int value = weekly.get(i);
            float height = Math.max(MIN_BAR_DP * density, chartHeight * value / max);
            float left = i * (barWidth + gap);
            rect.set(left, getHeight() - height, left + barWidth, getHeight());
            paintBar(i == n - 1, value == 0);
            canvas.drawRoundRect(rect, radius, radius, barPaint);
            if (value > 0) {
                canvas.drawText(
                        String.valueOf(value), rect.centerX(), rect.top - 4 * density, labelPaint);
            }
        }
    }

    private void paintBar(boolean current, boolean empty) {
        barPaint.setShader(null);
        barPaint.setAlpha(255);
        if (empty) {
            barPaint.setColor(ContextCompat.getColor(getContext(), R.color.inactive_gray));
        } else if (current) {
            barPaint.setShader(
                    new LinearGradient(
                            0,
                            rect.bottom,
                            0,
                            rect.top,
                            ContextCompat.getColor(getContext(), R.color.hot_orange),
                            ContextCompat.getColor(getContext(), R.color.neon_pink),
                            Shader.TileMode.CLAMP));
        } else {
            barPaint.setColor(ContextCompat.getColor(getContext(), R.color.brand_violet));
            barPaint.setAlpha(PAST_ALPHA);
        }
    }
}
