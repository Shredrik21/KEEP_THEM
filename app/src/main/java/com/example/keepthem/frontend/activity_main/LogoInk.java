package com.example.keepthem.frontend.activity_main;

import android.animation.ValueAnimator;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.view.HapticFeedbackConstants;
import android.view.animation.PathInterpolator;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

import java.util.ArrayList;
import java.util.List;

/**
 * The logo of "Победная" (Home with the day closed) is white; a tap pours the status scale HOT →
 * WARM → CHILLY → COLD into it from left to right with a soft front, the logo breathes to 106% and
 * a haptic tick lands when it is full. Another tap washes it back to white. Not saved: the logo is
 * white every time the screen opens (developer 2026-10-30: "не баг, а фича").
 */
final class LogoInk {
    static final long PAINT_MS = 900L;
    static final long WASH_MS = 450L;

    /** Width of the soft front, a share of the text width. */
    private static final float SOFT = 0.14f;

    private static final float BREATH = 1.06f;
    private static final long BREATH_UP_MS = 180L;
    private static final long BREATH_DOWN_MS = 320L;

    /** Colours of a horizontal gradient and where they sit (0 = left edge, 1 = right edge). */
    static final class Stops {
        final int[] colors;
        final float[] positions;

        Stops(int[] colors, float[] positions) {
            this.colors = colors;
            this.positions = positions;
        }
    }

    private final TextView logo;
    private final int[] scale;
    private final int white;
    private float progress;
    private ValueAnimator animator;

    private LogoInk(TextView logo) {
        this.logo = logo;
        this.white = ContextCompat.getColor(logo.getContext(), R.color.primary_text);
        this.scale =
                new int[] {
                    ContextCompat.getColor(logo.getContext(), R.color.hot_orange),
                    ContextCompat.getColor(logo.getContext(), R.color.neon_pink),
                    ContextCompat.getColor(logo.getContext(), R.color.brand_violet),
                    ContextCompat.getColor(logo.getContext(), R.color.cold_blue)
                };
    }

    /** White logo that takes the scale on tap. */
    static void attach(TextView logo) {
        LogoInk ink = new LogoInk(logo);
        logo.getPaint().setShader(null);
        logo.setTextColor(ink.white);
        logo.setOnClickListener(v -> ink.toggle());
    }

    private void toggle() {
        boolean paint = progress < 0.5f;
        if (animator != null) animator.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            apply(paint ? 1f : 0f);
            return;
        }
        ValueAnimator next = ValueAnimator.ofFloat(progress, paint ? 1f : 0f);
        next.setDuration(
                Math.round((paint ? PAINT_MS : WASH_MS) * Math.abs((paint ? 1f : 0f) - progress)));
        next.setInterpolator(new PathInterpolator(0.3f, 0f, 0.1f, 1f));
        next.addUpdateListener(a -> apply((float) a.getAnimatedValue()));
        if (paint) {
            breathe();
            next.addListener(
                    new android.animation.AnimatorListenerAdapter() {
                        private boolean cancelled;

                        @Override
                        public void onAnimationCancel(android.animation.Animator animation) {
                            cancelled = true;
                        }

                        @Override
                        public void onAnimationEnd(android.animation.Animator animation) {
                            if (!cancelled) {
                                logo.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                            }
                        }
                    });
        }
        animator = next;
        next.start();
    }

    private void breathe() {
        logo.animate()
                .scaleX(BREATH)
                .scaleY(BREATH)
                .setDuration(BREATH_UP_MS)
                .withEndAction(
                        () ->
                                logo.animate()
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(BREATH_DOWN_MS)
                                        .start())
                .start();
    }

    private void apply(float p) {
        progress = p;
        float width = logo.getWidth();
        if (width == 0f || p <= 0f) {
            logo.getPaint().setShader(null);
        } else {
            Stops stops = stops(p, scale, white);
            logo.getPaint()
                    .setShader(
                            new LinearGradient(
                                    0f,
                                    0f,
                                    width,
                                    0f,
                                    stops.colors,
                                    stops.positions,
                                    Shader.TileMode.CLAMP));
        }
        logo.invalidate();
    }

    /**
     * The gradient at {@code p} (0 white, 1 the whole scale): the scale stays where it is in the
     * text and shows up to a front that moves from the left edge past the right one; after a soft
     * edge of {@link #SOFT} the rest is white.
     */
    static Stops stops(float p, int[] scale, int white) {
        int last = scale.length - 1;
        if (p <= 0f) return new Stops(new int[] {white, white}, new float[] {0f, 1f});
        if (p >= 1f) {
            float[] even = new float[scale.length];
            for (int i = 0; i <= last; i++) even[i] = (float) i / last;
            return new Stops(scale.clone(), even);
        }
        float front = p * (1f + SOFT);
        float solid = front - SOFT;
        List<Integer> colors = new ArrayList<>();
        List<Float> positions = new ArrayList<>();
        if (solid <= 0f) {
            colors.add(lerp(scaleAt(scale, 0f), white, -solid / SOFT));
            positions.add(0f);
        } else {
            for (int i = 0; i <= last; i++) {
                float at = (float) i / last;
                if (at >= solid) break;
                colors.add(scale[i]);
                positions.add(at);
            }
            colors.add(scaleAt(scale, solid));
            positions.add(solid);
        }
        float end = Math.min(front, 1f);
        if (end > positions.get(positions.size() - 1)) {
            colors.add(white);
            positions.add(end);
        }
        if (end < 1f) {
            colors.add(white);
            positions.add(1f);
        }
        int[] c = new int[colors.size()];
        float[] pos = new float[positions.size()];
        for (int i = 0; i < c.length; i++) {
            c[i] = colors.get(i);
            pos[i] = positions.get(i);
        }
        return new Stops(c, pos);
    }

    private static int scaleAt(int[] scale, float at) {
        int last = scale.length - 1;
        float scaled = Math.max(0f, Math.min(1f, at)) * last;
        int i = Math.min(last - 1, (int) scaled);
        return lerp(scale[i], scale[i + 1], scaled - i);
    }

    private static int lerp(int from, int to, float t) {
        int a = channel(from, to, t, 24);
        int r = channel(from, to, t, 16);
        int g = channel(from, to, t, 8);
        int b = channel(from, to, t, 0);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int channel(int from, int to, float t, int shift) {
        int x = (from >>> shift) & 0xFF;
        int y = (to >>> shift) & 0xFF;
        return Math.round(x + (y - x) * t);
    }
}
