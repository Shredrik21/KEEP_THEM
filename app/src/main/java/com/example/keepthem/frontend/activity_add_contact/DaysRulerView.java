package com.example.keepthem.frontend.activity_add_contact;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.SeekBar;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

/**
 * Own term of the add sheet (mockup v6): a ruler of {@link ReminderTerm#RULER_MIN}–{@link
 * ReminderTerm#RULER_MAX} days with a tick per day and a long one every ten, a hot → pink fill up
 * to a white thumb with a hot_orange rim and glow, and the marks 2 · 30 · 60 · 90 under it. Dragged
 * by finger, a tick of haptics per day; TalkBack moves it a day at a time.
 */
public class DaysRulerView extends View {

    /** The ruler moved to a new number of days. */
    public interface Listener {
        void onDays(int days);
    }

    private static final float SIDE_DP = 11f;
    private static final float TRACK_Y_DP = 17.5f;
    private static final float TRACK_DP = 3f;
    private static final float TICKS_TOP_DP = 24f;
    private static final float MINOR_DP = 6f;
    private static final float MAJOR_DP = 10f;
    private static final float MAJOR_WIDTH_DP = 1.5f;
    private static final float THUMB_DP = 11f;
    private static final float RIM_DP = 3f;
    private static final float GLOW_DP = 8f;
    private static final float LABEL_SP = 11f;
    private static final float LABEL_GAP_DP = 6f;
    private static final float FADE_SHARE = 0.08f;
    private static final int MAJOR_EVERY = 10;
    private static final int TICK_MINOR = 0xFF3A4350;
    private static final int GLOW_ALPHA = 180;
    private static final int ALPHA_MAX = 255;
    private static final int[] MARKS = {2, 30, 60, 90};

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private final int hot;
    private final int pink;
    private final int tickMajor;

    private int days = ReminderTerm.RULER_MIN;
    @Nullable private Listener listener;

    public DaysRulerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        hot = ContextCompat.getColor(context, R.color.hot_orange);
        pink = ContextCompat.getColor(context, R.color.neon_pink);
        tickMajor = ContextCompat.getColor(context, R.color.chevron);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.segment_idle));
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setStrokeWidth(TRACK_DP * density);
        fillPaint.setStrokeCap(Paint.Cap.ROUND);
        fillPaint.setStrokeWidth(TRACK_DP * density);
        thumbPaint.setColor(ContextCompat.getColor(context, R.color.primary_text));
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(RIM_DP * density);
        rimPaint.setColor(hot);
        glowPaint.setColor(hot);
        glowPaint.setAlpha(GLOW_ALPHA);
        glowPaint.setMaskFilter(new BlurMaskFilter(GLOW_DP * density, BlurMaskFilter.Blur.NORMAL));
        labelPaint.setColor(tickMajor);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(
                TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_SP, LABEL_SP, getResources().getDisplayMetrics()));
        setFocusable(true);
    }

    public void setListener(@Nullable Listener listener) {
        this.listener = listener;
    }

    /** Puts the thumb on {@code value} (pulled into the ruler) without telling the listener. */
    public void setDays(int value) {
        days = ReminderTerm.onRuler(value);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height =
                Math.round(
                        (TICKS_TOP_DP + MAJOR_DP + LABEL_GAP_DP) * density
                                + labelPaint.getFontSpacing());
        setMeasuredDimension(
                getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec),
                resolveSize(height, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        fillPaint.setShader(
                new LinearGradient(left(), 0, right(), 0, hot, pink, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float trackY = TRACK_Y_DP * density;
        float thumbX = xOf(days);
        drawTicks(canvas);
        canvas.drawLine(left(), trackY, right(), trackY, trackPaint);
        canvas.drawLine(left(), trackY, thumbX, trackY, fillPaint);
        float labelY = (TICKS_TOP_DP + MAJOR_DP + LABEL_GAP_DP) * density - labelPaint.ascent();
        for (int mark : MARKS) {
            canvas.drawText(String.valueOf(mark), xOf(mark), labelY, labelPaint);
        }
        float radius = THUMB_DP * density;
        canvas.drawCircle(thumbX, trackY, radius, glowPaint);
        canvas.drawCircle(thumbX, trackY, radius, thumbPaint);
        canvas.drawCircle(thumbX, trackY, radius - RIM_DP * density / 2f, rimPaint);
    }

    /** A tick per day, a longer one every ten; both fade out at the ends. */
    private void drawTicks(Canvas canvas) {
        float top = TICKS_TOP_DP * density;
        int span = ReminderTerm.RULER_MAX - ReminderTerm.RULER_MIN;
        for (int i = 0; i <= span; i++) {
            float share = (float) i / span;
            float fade = Math.min(1f, Math.min(share, 1f - share) / FADE_SHARE);
            boolean major = i % MAJOR_EVERY == 0;
            tickPaint.setColor(major ? tickMajor : TICK_MINOR);
            tickPaint.setAlpha(Math.round(ALPHA_MAX * fade));
            tickPaint.setStrokeWidth((major ? MAJOR_WIDTH_DP : 1f) * density);
            float x = left() + (right() - left()) * share;
            canvas.drawLine(x, top, x, top + (major ? MAJOR_DP : MINOR_DP) * density, tickPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                moveTo(event.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                moveTo(event.getX());
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                getParent().requestDisallowInterceptTouchEvent(false);
                return true;
            case MotionEvent.ACTION_CANCEL:
                getParent().requestDisallowInterceptTouchEvent(false);
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void moveTo(float x) {
        float share = (x - left()) / (right() - left());
        int span = ReminderTerm.RULER_MAX - ReminderTerm.RULER_MIN;
        change(ReminderTerm.RULER_MIN + Math.round(Math.max(0f, Math.min(1f, share)) * span));
    }

    private void change(int value) {
        int next = ReminderTerm.onRuler(value);
        if (next == days) return;
        days = next;
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        invalidate();
        if (listener != null) listener.onDays(days);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(SeekBar.class.getName());
        info.setRangeInfo(
                AccessibilityNodeInfo.RangeInfo.obtain(
                        AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
                        ReminderTerm.RULER_MIN,
                        ReminderTerm.RULER_MAX,
                        days));
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }

    @Override
    public boolean performAccessibilityAction(int action, @Nullable Bundle arguments) {
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) {
            change(days + 1);
            return true;
        }
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            change(days - 1);
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    private float xOf(int value) {
        float share =
                (float) (value - ReminderTerm.RULER_MIN)
                        / (ReminderTerm.RULER_MAX - ReminderTerm.RULER_MIN);
        return left() + (right() - left()) * share;
    }

    private float left() {
        return SIDE_DP * density;
    }

    private float right() {
        return getWidth() - SIDE_DP * density;
    }
}
