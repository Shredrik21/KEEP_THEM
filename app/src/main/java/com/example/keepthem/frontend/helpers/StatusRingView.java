package com.example.keepthem.frontend.helpers;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/**
 * Contact avatar: the initial on a dark disc inside a ring. The ring shows the share of the day
 * limit that is left, drawn clockwise from the top in the status colour over a dim track.
 */
public class StatusRingView extends View {
    private static final float STROKE_DP = 3f;
    private static final float TEXT_SHARE = 0.4f;
    private static final int TRACK_ALPHA = 110;
    /** Smallest arc, so a cold contact still shows a ring in its colour. */
    private static final float MIN_ARC = 0.12f;
    private static final float START_ANGLE = -90f;
    private static final float FULL_CIRCLE = 360f;

    private final Paint discPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final float stroke;

    private String initial = "";
    private float fraction;

    public StatusRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        stroke = STROKE_DP * getResources().getDisplayMetrics().density;
        discPaint.setColor(ContextCompat.getColor(context, R.color.background));
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(stroke);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(stroke);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        textPaint.setColor(ContextCompat.getColor(context, R.color.primary_text));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        setStatus(ConnectionStatus.COLD, 0, 1);
    }

    /** Status colour and the ring fill: {@code daysLeft / thresholdDays}, clamped to 0..1. */
    public void setStatus(ConnectionStatus status, long daysLeft, int thresholdDays) {
        int color = ContextCompat.getColor(getContext(), ConnectionStatusColorHelper.of(status));
        arcPaint.setColor(color);
        trackPaint.setColor(color);
        trackPaint.setAlpha(TRACK_ALPHA);
        fraction =
                thresholdDays <= 0
                        ? 0f
                        : Math.min(1f, Math.max(0f, daysLeft / (float) thresholdDays));
        invalidate();
    }

    public void setName(String name) {
        String trimmed = name == null ? "" : name.trim();
        initial =
                trimmed.isEmpty()
                        ? "?"
                        : new String(Character.toChars(trimmed.codePointAt(0))).toUpperCase();
        setContentDescription(name);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = (size - stroke) / 2f;
        canvas.drawCircle(cx, cy, radius, discPaint);
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        canvas.drawOval(oval, trackPaint);
        canvas.drawArc(
                oval, START_ANGLE, FULL_CIRCLE * Math.max(MIN_ARC, fraction), false, arcPaint);
        textPaint.setTextSize(size * TEXT_SHARE);
        float baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(initial, cx, baseline, textPaint);
    }
}
