package com.example.keepthem.frontend.activity_main;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.text.Layout;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

/**
 * The logo of "Победная" (Home with the day closed): white at first; a tap sends a wave through the
 * letters from the letter under the finger. Each letter hops, lands with a small bounce and a
 * haptic tick, and takes its colour of the status scale HOT → COLD as the wave reaches it. Every
 * next tap rolls the colours one status further, back and forth along the scale, from wherever the
 * finger is (developer 2026-10-30: the plain left-to-right fill was "банально", wanted something to
 * play with). Not saved: the logo is white every time the screen opens.
 */
public class WaveLogoView extends AppCompatTextView {
    /** Full hop height, a share of the text size. */
    private static final float HOP_HEIGHT = 0.32f;

    /** A letter ticks when it lands, this share into its hop. */
    private static final int LAND_SHARE = 5;

    private final int white;
    private final int[] scale;

    private int[] fromColors = new int[0];
    private int[] toColors = new int[0];
    private float[] fromLift = new float[0];
    private boolean[] ticked = new boolean[0];
    private float shift = -LogoWave.SHIFT_STEP;
    private boolean inked;
    private int origin;
    private long elapsed = Long.MAX_VALUE;
    private float touchX = -1f;
    @Nullable private ValueAnimator wave;

    public WaveLogoView(@NonNull Context context) {
        this(context, null);
    }

    public WaveLogoView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, android.R.attr.textViewStyle);
    }

    public WaveLogoView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        white = ContextCompat.getColor(context, R.color.primary_text);
        scale =
                new int[] {
                    ContextCompat.getColor(context, R.color.hot_orange),
                    ContextCompat.getColor(context, R.color.neon_pink),
                    ContextCompat.getColor(context, R.color.brand_violet),
                    ContextCompat.getColor(context, R.color.cold_blue)
                };
        setTextColor(white);
        setOnClickListener(v -> ripple());
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) touchX = event.getX();
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (wave != null) wave.cancel();
        super.onDetachedFromWindow();
    }

    /** Starts a wave from the letter under the finger (the middle one for a keyboard click). */
    private void ripple() {
        int count = length();
        if (count == 0) return;
        int[] now = currentColors(count);
        float[] lift = currentLift(count);
        shift += LogoWave.SHIFT_STEP;
        inked = true;
        origin = letterAt(touchX, count);
        touchX = -1f;
        fromColors = now;
        fromLift = lift;
        toColors = new int[count];
        for (int i = 0; i < count; i++) toColors[i] = LogoWave.colorAt(i, count, shift, scale);
        ticked = new boolean[count];
        if (wave != null) wave.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            elapsed = Long.MAX_VALUE;
            invalidate();
            return;
        }
        long duration = LogoWave.durationMs(count, origin);
        ValueAnimator next = ValueAnimator.ofFloat(0f, duration);
        next.setDuration(duration);
        next.setInterpolator(new LinearInterpolator());
        next.addUpdateListener(
                a -> {
                    elapsed = (long) (float) a.getAnimatedValue();
                    tickLanded(count);
                    invalidate();
                });
        wave = next;
        elapsed = 0L;
        next.start();
    }

    /** A light tick for each letter as it lands from its hop. */
    private void tickLanded(int count) {
        long landMs = LogoWave.HOP_MS / LAND_SHARE;
        for (int i = 0; i < count; i++) {
            if (ticked[i] || isSpace(i)) continue;
            if (elapsed >= LogoWave.reachMs(i, origin) + landMs) {
                ticked[i] = true;
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        Layout layout = getLayout();
        int count = length();
        if (!inked || layout == null || layout.getLineCount() != 1 || toColors.length != count) {
            super.onDraw(canvas);
            return;
        }
        CharSequence text = getText();
        float left = getTotalPaddingLeft();
        float baseline = getTotalPaddingTop() + layout.getLineBaseline(0);
        for (int i = 0; i < count; i++) {
            if (isSpace(i)) continue;
            getPaint().setColor(colorOf(i));
            float x = left + layout.getPrimaryHorizontal(i);
            canvas.drawText(text, i, i + 1, x, baseline - liftOf(i), getPaint());
        }
    }

    private int colorOf(int i) {
        if (elapsed == Long.MAX_VALUE) return toColors[i];
        long local = elapsed - LogoWave.reachMs(i, origin);
        if (local <= 0) return fromColors[i];
        if (local >= LogoWave.INK_MS) return toColors[i];
        return LogoWave.lerp(fromColors[i], toColors[i], (float) local / LogoWave.INK_MS);
    }

    /** Height above the line, px: the new hop plus what is left of an interrupted one. */
    private float liftOf(int i) {
        if (elapsed == Long.MAX_VALUE) return 0f;
        long local = elapsed - LogoWave.reachMs(i, origin);
        float hop = LogoWave.hop((float) local / LogoWave.HOP_MS) * getTextSize() * HOP_HEIGHT;
        float settle = Math.max(0f, 1f - elapsed / (2f * LogoWave.STAGGER_MS));
        return hop + fromLift[i] * settle;
    }

    private int[] currentColors(int count) {
        int[] colors = new int[count];
        for (int i = 0; i < count; i++) {
            colors[i] = inked && toColors.length == count ? colorOf(i) : white;
        }
        return colors;
    }

    private float[] currentLift(int count) {
        float[] lift = new float[count];
        if (fromLift.length != count) return lift;
        for (int i = 0; i < count; i++) lift[i] = liftOf(i);
        return lift;
    }

    private int letterAt(float x, int count) {
        Layout layout = getLayout();
        if (x < 0f || layout == null) return count / 2;
        int offset = layout.getOffsetForHorizontal(0, x - getTotalPaddingLeft());
        return Math.max(0, Math.min(count - 1, offset));
    }

    private boolean isSpace(int i) {
        return Character.isWhitespace(getText().charAt(i));
    }
}
