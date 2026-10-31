package com.example.keepthem.frontend.helpers;

import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;

import androidx.annotation.Nullable;

import java.util.function.LongConsumer;

/**
 * Page entrances of Home and Contacts (spec motion-home-contacts, items 1 and 5), played each time
 * the page comes on screen, like the charts of Statistics: blocks rise and fade in one after
 * another, numbers count up from 0. With system animations off nothing moves.
 */
public final class Entrance {
    private static final float COUNT_EASE = 1.5f;
    private static final float START_ALPHA = 0.85f;

    private Entrance() {}

    public static boolean enabled() {
        return ValueAnimator.areAnimatorsEnabled();
    }

    /**
     * {@code view} rises {@code riseDp} and brightens from 85% over {@code durationMs} after {@code delayMs}.
     */
    public static void rise(View view, float riseDp, long durationMs, long delayMs) {
        view.animate().cancel();
        if (!enabled()) {
            view.setAlpha(1f);
            view.setTranslationY(0f);
            return;
        }
        // Content never disappears (developer 2026-10-31): it only dims a little and shifts.
        view.setAlpha(START_ALPHA);
        view.setTranslationY(riseDp * view.getResources().getDisplayMetrics().density);
        // Ease-out of the mockup, cubic-bezier(.2, .8, .2, 1).
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(durationMs)
                .setInterpolator(new PathInterpolator(0.2f, 0.8f, 0.2f, 1f))
                .start();
    }

    /**
     * Counts from 0 up to {@code to} over {@code durationMs}, easing out; {@code show} gets every
     * value and the last one is always {@code to}. Null when there is nothing to count.
     */
    @Nullable
    public static ValueAnimator countUp(long to, long durationMs, long delayMs, LongConsumer show) {
        if (!enabled() || to <= 0) {
            show.accept(to);
            return null;
        }
        show.accept(0);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setStartDelay(delayMs);
        animator.setDuration(durationMs);
        animator.setInterpolator(new DecelerateInterpolator(COUNT_EASE));
        animator.addUpdateListener(a -> show.accept(Math.round(to * (float) a.getAnimatedValue())));
        animator.start();
        return animator;
    }
}
