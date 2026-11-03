package com.example.keepthem.frontend.activity_add_contact;

import android.animation.ArgbEvaluator;
import android.animation.Keyframe;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.keepthem.R;

/**
 * Ring of the add sheet (mockup v6): empty name — a thin dashed border_strong circle with a grey
 * "?"; from the first letter the hot_orange arc draws itself closed with a glow (450 ms) and the
 * initial turns white. {@link #pulse()} flashes it once after "Добавить". The view is 80dp for a
 * 64dp ring: the glow needs room.
 */
public class NameRingView extends View {
    private static final long CLOSE_MS = 450L;
    private static final long PULSE_MS = 700L;
    private static final float PULSE_SCALE = 1.12f;
    private static final float PULSE_PEAK = 0.35f;
    private static final float RING_DP = 64f;
    private static final float RADIUS_DP = 29f;
    private static final float BASE_STROKE_DP = 1.5f;
    private static final float ARC_STROKE_DP = 3f;
    private static final float DASH_DP = 3f;
    private static final float GAP_DP = 5f;
    private static final float GLOW_DP = 7f;
    private static final float GLOW_ALPHA = 0.75f;
    private static final float INITIAL_SP = 26f;
    private static final int INITIAL_WEIGHT = 800;
    private static final int DISC_CENTER = 0xFF18120C;
    private static final float START_ANGLE = -90f;
    private static final float FULL_CIRCLE = 360f;
    private static final int ALPHA_MAX = 255;

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint discPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final ArgbEvaluator argb = new ArgbEvaluator();
    private final float density;
    private final int faintColor;
    private final int textColor;

    private String initial = "?";
    private float progress;
    @Nullable private ValueAnimator closing;

    public NameRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        basePaint.setStyle(Paint.Style.STROKE);
        basePaint.setStrokeWidth(BASE_STROKE_DP * density);
        basePaint.setColor(ContextCompat.getColor(context, R.color.border_strong));
        basePaint.setPathEffect(
                new DashPathEffect(new float[] {DASH_DP * density, GAP_DP * density}, 0));
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(ARC_STROKE_DP * density);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(ContextCompat.getColor(context, R.color.hot_orange));
        glowPaint.set(arcPaint);
        glowPaint.setMaskFilter(new BlurMaskFilter(GLOW_DP * density, BlurMaskFilter.Blur.NORMAL));
        faintColor = ContextCompat.getColor(context, R.color.chevron);
        textColor = ContextCompat.getColor(context, R.color.primary_text);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(
                TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_SP,
                        INITIAL_SP,
                        getResources().getDisplayMetrics()));
        textPaint.setTypeface(
                Typeface.create(
                        ResourcesCompat.getFont(context, R.font.exo2), INITIAL_WEIGHT, true));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** The typed name: its first letter goes inside; the ring closes or opens to match. */
    public void setName(@Nullable String name) {
        String trimmed = name == null ? "" : name.trim();
        String next =
                trimmed.isEmpty()
                        ? "?"
                        : new String(Character.toChars(trimmed.codePointAt(0))).toUpperCase();
        if (!next.equals(initial)) {
            initial = next;
            invalidate();
        }
        animateTo(trimmed.isEmpty() ? 0f : 1f);
    }

    /** "Добавить": the ring swells to 112% and back. */
    public void pulse() {
        Keyframe start = Keyframe.ofFloat(0f, 1f);
        Keyframe peak = Keyframe.ofFloat(PULSE_PEAK, PULSE_SCALE);
        Keyframe end = Keyframe.ofFloat(1f, 1f);
        ObjectAnimator animator =
                ObjectAnimator.ofPropertyValuesHolder(
                        this,
                        PropertyValuesHolder.ofKeyframe(SCALE_X, start, peak, end),
                        PropertyValuesHolder.ofKeyframe(SCALE_Y, start, peak, end));
        animator.setDuration(PULSE_MS);
        animator.start();
    }

    private void animateTo(float target) {
        if (closing != null) closing.cancel();
        if (progress == target) return;
        closing = ValueAnimator.ofFloat(progress, target);
        closing.setDuration(CLOSE_MS);
        closing.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        closing.addUpdateListener(
                a -> {
                    progress = (float) a.getAnimatedValue();
                    invalidate();
                });
        closing.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        discPaint.setShader(
                new RadialGradient(
                        w / 2f,
                        h / 2f,
                        RING_DP / 2f * density,
                        DISC_CENTER,
                        0x00000000,
                        Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = RADIUS_DP * density;
        canvas.drawCircle(cx, cy, RING_DP / 2f * density, discPaint);
        canvas.drawCircle(cx, cy, radius, basePaint);
        if (progress > 0f) {
            oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
            float sweep = FULL_CIRCLE * progress;
            glowPaint.setAlpha(Math.round(GLOW_ALPHA * progress * ALPHA_MAX));
            canvas.drawArc(oval, START_ANGLE, sweep, false, glowPaint);
            canvas.drawArc(oval, START_ANGLE, sweep, false, arcPaint);
        }
        textPaint.setColor((int) argb.evaluate(progress, faintColor, textColor));
        float baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(initial, cx, baseline, textPaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (closing != null) closing.cancel();
        super.onDetachedFromWindow();
    }
}
