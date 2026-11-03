package com.example.keepthem.frontend.activity_add_contact;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

import com.example.keepthem.R;
import com.example.keepthem.frontend.contact_detail.NoteSheet;
import com.example.keepthem.usecase.contact.CreateContactUseCase.NoteDraft;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Notes of the add sheet v6, typed in the sheet: "Заметка" opens a field with "Напомнить" (date and
 * time pickers of the note editor) and "Готово". A finished note is a two-line card with its
 * reminder date on the right; a tap edits it again, an emptied one is removed. A long press on a
 * set "Напомнить" clears the reminder.
 */
final class FormNotes {
    private static final long FOCUS_DELAY_MS = 80L;
    private static final float BELL_RADIUS_DP = 10f;
    private static final int BELL_DP = 14;
    private static final int CARD_BELL_DP = 12;
    private static final int CARD_GAP_DP = 8;
    private static final float CARD_TEXT_SP = 14.5f;
    private static final float CARD_WHEN_SP = 12.5f;
    private static final Locale RU = new Locale("ru");

    private final Context context;
    private final float density;
    private final LinearLayout list;
    private final View editor;
    private final EditText text;
    private final TextView bell;
    private final View addButton;
    private final List<NoteDraft> notes = new ArrayList<>();

    /** Index of the note in the editor: -1 none, {@code notes.size()} a new one. */
    private int editing = -1;

    private long reminderAt;

    FormNotes(View root, FragmentManager fragments) {
        context = root.getContext();
        density = context.getResources().getDisplayMetrics().density;
        list = root.findViewById(R.id.add_contact_notes);
        editor = root.findViewById(R.id.note_editor);
        text = root.findViewById(R.id.note_editor_text);
        bell = root.findViewById(R.id.note_editor_bell);
        addButton = root.findViewById(R.id.add_note_button);

        addButton.setOnClickListener(v -> open(notes.size()));
        root.findViewById(R.id.note_editor_done).setOnClickListener(v -> done());
        bell.setOnClickListener(
                v ->
                        NoteSheet.pickDateAndTime(
                                context,
                                fragments,
                                reminderAt,
                                at -> {
                                    reminderAt = at;
                                    paintBell();
                                }));
        bell.setOnLongClickListener(
                v -> {
                    if (reminderAt <= 0) return false;
                    reminderAt = 0L;
                    paintBell();
                    return true;
                });
        render();
    }

    /** Notes to save, the one in the editor included. */
    List<NoteDraft> notes() {
        keepTyped();
        return List.copyOf(notes);
    }

    void restore(List<NoteDraft> saved) {
        notes.addAll(saved);
        render();
    }

    private void open(int index) {
        if (editing >= 0) done();
        editing = Math.min(index, notes.size());
        NoteDraft note = editing < notes.size() ? notes.get(editing) : null;
        text.setText(note == null ? "" : note.title());
        text.setSelection(text.length());
        reminderAt = note == null ? 0L : note.reminderAt();
        paintBell();
        Reveal.toggle(editor, true, Reveal.FIELD_MS);
        render();
        text.postDelayed(
                () -> {
                    text.requestFocus();
                    keyboard().showSoftInput(text, InputMethodManager.SHOW_IMPLICIT);
                },
                FOCUS_DELAY_MS);
    }

    private void done() {
        keepTyped();
        editing = -1;
        keyboard().hideSoftInputFromWindow(text.getWindowToken(), 0);
        text.clearFocus();
        Reveal.toggle(editor, false, Reveal.FIELD_MS);
        render();
    }

    /** Writes the editor into the list: an empty text removes the note. */
    private void keepTyped() {
        if (editing < 0) return;
        String typed = text.getText().toString().trim();
        boolean existing = editing < notes.size();
        if (typed.isEmpty()) {
            if (existing) notes.remove(editing);
            editing = notes.size();
            return;
        }
        NoteDraft draft = new NoteDraft(typed, reminderAt);
        if (existing) {
            notes.set(editing, draft);
        } else {
            notes.add(draft);
            editing = notes.size() - 1;
        }
    }

    private void render() {
        list.removeAllViews();
        for (int i = 0; i < notes.size(); i++) {
            if (i == editing) continue;
            int index = i;
            View card = card(notes.get(i));
            card.setOnClickListener(v -> open(index));
            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
            params.topMargin = list.getChildCount() == 0 ? 0 : dp(CARD_GAP_DP);
            list.addView(card, params);
        }
        list.setVisibility(list.getChildCount() == 0 ? View.GONE : View.VISIBLE);
        addButton.setVisibility(editing >= 0 ? View.GONE : View.VISIBLE);
    }

    private View card(NoteDraft note) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setBackgroundResource(R.drawable.add_contact_note_card);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setMinimumHeight(dp(44));
        TextView body = new TextView(context);
        body.setText(note.title());
        body.setMaxLines(2);
        body.setEllipsize(TextUtils.TruncateAt.END);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, CARD_TEXT_SP);
        body.setTextColor(ContextCompat.getColor(context, R.color.primary_text));
        card.addView(
                body, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (note.reminderAt() > 0) {
            TextView when = new TextView(context);
            when.setText(format("d MMMM", note.reminderAt()));
            when.setTextSize(TypedValue.COMPLEX_UNIT_SP, CARD_WHEN_SP);
            when.setTextColor(ContextCompat.getColor(context, R.color.hot_orange_text));
            when.setCompoundDrawablesRelative(
                    bellIcon(R.color.hot_orange_text, CARD_BELL_DP), null, null, null);
            when.setCompoundDrawablePadding(dp(4));
            when.setPadding(dp(10), dp(2), 0, 0);
            card.addView(when);
        }
        return card;
    }

    /** "Напомнить" on the tile surface, or the picked date and time in warm colours. */
    private void paintBell() {
        boolean set = reminderAt > 0;
        int color = set ? R.color.hot_orange_text : R.color.secondary_text;
        bell.setText(
                set
                        ? format("d MMMM, HH:mm", reminderAt)
                        : context.getString(R.string.add_contact_note_remind));
        bell.setTextColor(ContextCompat.getColor(context, color));
        bell.setCompoundDrawablesRelative(bellIcon(color, BELL_DP), null, null, null);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(BELL_RADIUS_DP * density);
        background.setColor(ContextCompat.getColor(context, R.color.channel_tile_surface));
        background.setStroke(
                Math.round(density),
                ContextCompat.getColor(
                        context, set ? R.color.hot_orange_50 : R.color.border_strong));
        bell.setBackground(background);
    }

    private Drawable bellIcon(@ColorRes int color, int sizeDp) {
        Drawable icon = ContextCompat.getDrawable(context, R.drawable.ic_bell).mutate();
        icon.setTintList(ColorStateList.valueOf(ContextCompat.getColor(context, color)));
        icon.setBounds(0, 0, dp(sizeDp), dp(sizeDp));
        return icon;
    }

    /** Russian dates whatever the phone language ("15 ноября"). */
    private static String format(String pattern, long at) {
        return new SimpleDateFormat(pattern, RU).format(new Date(at));
    }

    private InputMethodManager keyboard() {
        return context.getSystemService(InputMethodManager.class);
    }

    private int dp(float value) {
        return Math.round(value * density);
    }
}
