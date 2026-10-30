package com.example.keepthem.frontend.helpers;

import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.google.android.material.snackbar.Snackbar;

/**
 * Messages to the user as dark Snackbars instead of toasts: plain ones, errors and "done, undo?"
 * with the "Отменить" action in hot_orange_text.
 */
public final class Feedback {

    /** Long enough to notice a wrong tap and undo it. */
    private static final int UNDO_DURATION_MS = 6000;

    private Feedback() {}

    public static void show(View view, CharSequence text) {
        make(view, text, Snackbar.LENGTH_SHORT, null).show();
    }

    /** Errors stay a little longer. */
    public static void error(View view, CharSequence text) {
        make(view, text, Snackbar.LENGTH_LONG, null).show();
    }

    public static void showUndo(
            View view, CharSequence text, @Nullable View anchor, Runnable undo) {
        Snackbar bar = make(view, text, UNDO_DURATION_MS, anchor);
        bar.setAction(R.string.feedback_undo, v -> undo.run());
        bar.show();
    }

    /** A message with its own action, e.g. "Заметка удалена · Вернуть". */
    public static void showAction(
            View view, CharSequence text, int actionText, Runnable action) {
        Snackbar bar = make(view, text, UNDO_DURATION_MS, null);
        bar.setAction(actionText, v -> action.run());
        bar.show();
    }

    private static Snackbar make(
            View view, CharSequence text, int duration, @Nullable View anchor) {
        Snackbar bar = Snackbar.make(view, text, duration);
        bar.setBackgroundTint(
                ContextCompat.getColor(view.getContext(), R.color.background_button_dark_blue));
        bar.setTextColor(ContextCompat.getColor(view.getContext(), R.color.primary_text));
        bar.setActionTextColor(ContextCompat.getColor(view.getContext(), R.color.hot_orange_text));
        if (anchor != null) bar.setAnchorView(anchor);
        return bar;
    }
}
