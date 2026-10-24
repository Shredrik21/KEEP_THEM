package com.example.keepthem.frontend.helpers;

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
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/**
 * HOT → COLD gradient line with a white marker at how much of the day limit has passed: at the left
 * right after a talk, at the right when the contact has gone cold.
 */
public class TemperatureScaleView extends View {
    private static final float LINE_DP = 4f;
    private static final float MARKER_DP = 14f;
    private static final float MARKER_BORDER_DP = 3f;

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF line = new RectF();
    private final float lineHeight;
    private final float markerRadius;
    private final float borderWidth;
    private float position;

    public TemperatureScaleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        lineHeight = LINE_DP * density;
        markerRadius = MARKER_DP * density / 2f;
        borderWidth = MARKER_BORDER_DP * density;
        markerPaint.setColor(ContextCompat.getColor(context, R.color.primary_text));
        borderPaint.setColor(ContextCompat.getColor(context, R.color.background));
    }

    /** Marker at {@code 1 - daysLeft / thresholdDays}, clamped to 0..1. */
    public void setProgress(long daysLeft, int thresholdDays) {
        position =
                thresholdDays <= 0
                        ? 1f
                        : Math.min(1f, Math.max(0f, 1f - daysLeft / (float) thresholdDays));
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        int[] colors = new int[ConnectionStatus.values().length];
        for (ConnectionStatus status : ConnectionStatus.values()) {
            colors[status.ordinal()] =
                    ContextCompat.getColor(getContext(), ConnectionStatusColorHelper.of(status));
        }
        linePaint.setShader(
                new LinearGradient(
                        markerRadius, 0, w - markerRadius, 0, colors, null, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cy = getHeight() / 2f;
        float start = markerRadius;
        float end = getWidth() - markerRadius;
        line.set(start, cy - lineHeight / 2f, end, cy + lineHeight / 2f);
        canvas.drawRoundRect(line, lineHeight / 2f, lineHeight / 2f, linePaint);
        float cx = start + (end - start) * position;
        canvas.drawCircle(cx, cy, markerRadius, borderPaint);
        canvas.drawCircle(cx, cy, markerRadius - borderWidth, markerPaint);
    }
}
