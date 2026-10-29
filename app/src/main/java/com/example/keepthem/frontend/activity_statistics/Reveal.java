package com.example.keepthem.frontend.activity_statistics;

import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.annotation.Nullable;

/**
 * Grows a chart in when its page comes on screen: {@link #play()} from the page's onResume, and
 * {@link #onData(boolean)} whenever the chart gets data, since Room may answer after the page is
 * shown. The chart draws itself scaled by {@link #progress()}; without system animations it is
 * drawn whole at once.
 */
final class Reveal {
    private static final long DURATION_MS = 700L;

    private final View chart;
    private float progress = 1f;
    private boolean waiting;
    private boolean hasData;
    @Nullable private ValueAnimator running;

    Reveal(View chart) {
        this.chart = chart;
    }

    /** 0..1: how far the chart has grown in. */
    float progress() {
        return progress;
    }

    /** The page is on screen: grow in now, or as soon as the data comes. */
    void play() {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        if (!hasData) {
            waiting = true;
            return;
        }
        start();
    }

    void onData(boolean hasData) {
        this.hasData = hasData;
        if (hasData && waiting) start();
    }

    private void start() {
        waiting = false;
        if (running != null) running.cancel();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(DURATION_MS);
        animator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        animator.addUpdateListener(
                a -> {
                    progress = (float) a.getAnimatedValue();
                    chart.invalidate();
                });
        running = animator;
        progress = 0f;
        animator.start();
    }
}
