package com.example.keepthem.frontend.helpers;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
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
 * Contact avatar ring that accumulates silence (verdict C, item 11): the arc grows clockwise from
 * the top by {@code min(daysSince / threshold, 1)} in the status colour over a dim track. Once the
 * limit has passed the ring is full and a thin cold_blue halo appears around it. The centre shows
 * the initial (list rows) or the days of silence (contact screen).
 */
public class StatusRingView extends View {
    private static final float STROKE_DP = 3f;
    private static final float HALO_DP = 1.5f;
    private static final float HALO_GAP_DP = 2.5f;
    private static final float TEXT_SHARE = 0.4f;
    private static final float DAYS_SHARE = 0.32f;
    private static final float CAPTION_SHARE = 0.13f;
    private static final int TRACK_ALPHA = 70;
    private static final float START_ANGLE = -90f;
    private static final float FULL_CIRCLE = 360f;
    private static final long WARM_UP_MS = 600L;
    private static final float PULSE_SCALE = 1.08f;

    private final Paint discPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint captionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final float stroke;
    private final float haloStroke;
    private final float haloGap;

    private String centre = "";
    @Nullable private String caption;
    private float fraction;
    private boolean overdue;
    @Nullable private ValueAnimator warmUp;

    public StatusRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        stroke = STROKE_DP * density;
        haloStroke = HALO_DP * density;
        haloGap = HALO_GAP_DP * density;
        discPaint.setColor(ContextCompat.getColor(context, R.color.background));
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(stroke);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(stroke);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        haloPaint.setStyle(Paint.Style.STROKE);
        haloPaint.setStrokeWidth(haloStroke);
        haloPaint.setColor(ContextCompat.getColor(context, R.color.cold_blue));
        textPaint.setColor(ContextCompat.getColor(context, R.color.primary_text));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        captionPaint.setColor(ContextCompat.getColor(context, R.color.secondary_text));
        captionPaint.setTextAlign(Paint.Align.CENTER);
        setStatus(ConnectionStatus.HOT, 0, 0);
    }

    /**
     * Status colour and silence: {@code daysSince / thresholdDays}; at or over 1 the halo shows.
     */
    public void setSilence(ConnectionStatus status, double silence) {
        cancelWarmUp();
        int color = ContextCompat.getColor(getContext(), ConnectionStatusColorHelper.of(status));
        setRingColor(color);
        fraction = (float) Math.min(1d, Math.max(0d, silence));
        overdue = silence >= 1d;
        invalidate();
    }

    /** Silence from whole days, for callers without the exact time. */
    public void setStatus(ConnectionStatus status, long daysSince, int thresholdDays) {
        setSilence(status, thresholdDays <= 0 ? 0d : daysSince / (double) thresholdDays);
    }

    /** List rows: the first letter of the name. */
    public void setName(String name) {
        String trimmed = name == null ? "" : name.trim();
        centre =
                trimmed.isEmpty()
                        ? "?"
                        : new String(Character.toChars(trimmed.codePointAt(0))).toUpperCase();
        caption = null;
        setContentDescription(name);
        invalidate();
    }

    /** Contact screen: the days of silence with a small caption under them. */
    public void setDays(long days, String daysCaption, String description) {
        centre = String.valueOf(days);
        caption = daysCaption;
        setContentDescription(description);
        invalidate();
    }

    /**
     * "Warming up" after a logged talk (verdict C, item 12): the arc winds back counter-clockwise
     * to zero in 600 ms while its colour flows into hot_orange, with a light pulse. With system
     * animations off the ring just jumps to the warm state.
     */
    public void warmUp() {
        cancelWarmUp();
        int hot = ContextCompat.getColor(getContext(), R.color.hot_orange);
        overdue = false;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            setRingColor(hot);
            fraction = 0f;
            invalidate();
            return;
        }
        float from = fraction;
        int fromColor = arcPaint.getColor();
        ArgbEvaluator colors = new ArgbEvaluator();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(WARM_UP_MS);
        animator.addUpdateListener(
                a -> {
                    float t = (float) a.getAnimatedValue();
                    fraction = from * (1f - t);
                    setRingColor((int) colors.evaluate(t, fromColor, hot));
                    float pulse = 1f + (PULSE_SCALE - 1f) * (float) Math.sin(Math.PI * t);
                    setScaleX(pulse);
                    setScaleY(pulse);
                    invalidate();
                });
        animator.addListener(
                new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        setScaleX(1f);
                        setScaleY(1f);
                    }
                });
        warmUp = animator;
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelWarmUp();
        super.onDetachedFromWindow();
    }

    private void cancelWarmUp() {
        if (warmUp != null) warmUp.cancel();
        warmUp = null;
        setScaleX(1f);
        setScaleY(1f);
    }

    private void setRingColor(int color) {
        arcPaint.setColor(color);
        trackPaint.setColor(color);
        trackPaint.setAlpha(TRACK_ALPHA);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float outer = size / 2f;
        float radius = outer - haloStroke - haloGap - stroke / 2f;
        canvas.drawCircle(cx, cy, radius, discPaint);
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        canvas.drawOval(oval, trackPaint);
        if (fraction > 0f) {
            canvas.drawArc(oval, START_ANGLE, FULL_CIRCLE * fraction, false, arcPaint);
        }
        if (overdue) canvas.drawCircle(cx, cy, outer - haloStroke / 2f, haloPaint);
        drawCentre(canvas, size, cx, cy);
    }

    private void drawCentre(Canvas canvas, float size, float cx, float cy) {
        if (caption == null) {
            textPaint.setTextSize(size * TEXT_SHARE);
            float baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f;
            canvas.drawText(centre, cx, baseline, textPaint);
            return;
        }
        textPaint.setTextSize(size * DAYS_SHARE);
        captionPaint.setTextSize(size * CAPTION_SHARE);
        float numberHeight = textPaint.descent() - textPaint.ascent();
        float captionHeight = captionPaint.descent() - captionPaint.ascent();
        float top = cy - (numberHeight + captionHeight) / 2f;
        canvas.drawText(centre, cx, top - textPaint.ascent(), textPaint);
        canvas.drawText(caption, cx, top + numberHeight - captionPaint.ascent(), captionPaint);
    }
}
