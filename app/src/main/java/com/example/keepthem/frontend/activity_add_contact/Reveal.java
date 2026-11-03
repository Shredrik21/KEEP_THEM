package com.example.keepthem.frontend.activity_add_contact;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;

import com.example.keepthem.R;

/**
 * Opens a panel of the add sheet in place by growing its height from 0 (and shrinks it back), as
 * the mockup's {@code grid-template-rows: 0fr → 1fr}. The content keeps its size and is clipped.
 */
final class Reveal {
    static final long PANEL_MS = 280L;
    static final long FIELD_MS = 250L;

    private Reveal() {}

    /** Open or opening. */
    static boolean isOpen(View panel) {
        Object state = panel.getTag(R.id.add_contact_reveal_open);
        return state instanceof Boolean ? (Boolean) state : panel.getVisibility() == View.VISIBLE;
    }

    static void toggle(View panel, boolean open, long durationMs) {
        if (open == isOpen(panel)) return;
        panel.setTag(R.id.add_contact_reveal_open, open);
        Object running = panel.getTag(R.id.add_contact_reveal);
        if (running instanceof ValueAnimator) ((ValueAnimator) running).cancel();
        int from = panel.getVisibility() == View.VISIBLE ? panel.getHeight() : 0;
        int to = open ? measure(panel) : 0;
        ViewGroup.LayoutParams params = panel.getLayoutParams();
        params.height = from;
        panel.setLayoutParams(params);
        panel.setVisibility(View.VISIBLE);
        ValueAnimator animator = ValueAnimator.ofInt(from, to);
        animator.setDuration(durationMs);
        animator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        animator.addUpdateListener(
                a -> {
                    params.height = (int) a.getAnimatedValue();
                    panel.setLayoutParams(params);
                });
        animator.addListener(
                new AnimatorListenerAdapter() {
                    private boolean cancelled;

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        cancelled = true;
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (cancelled) return;
                        panel.setTag(R.id.add_contact_reveal, null);
                        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        panel.setLayoutParams(params);
                        panel.setVisibility(open ? View.VISIBLE : View.GONE);
                    }
                });
        panel.setTag(R.id.add_contact_reveal, animator);
        animator.start();
    }

    /** Height of the panel's content at its parent's width. */
    private static int measure(View panel) {
        View parent = (View) panel.getParent();
        int width = parent.getWidth() - parent.getPaddingLeft() - parent.getPaddingRight();
        panel.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return panel.getMeasuredHeight();
    }
}
