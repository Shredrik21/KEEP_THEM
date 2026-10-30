package com.example.keepthem.frontend.contact_detail;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.frontend.helpers.Sheets;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.usecase.note.SaveNoteUseCase;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Note editor of the contact card (2026-10-30), instead of the inline field with "Сохранить ·
 * Напомнить": a W sheet with a multi-line field, the reminder pill and the main button. The pill
 * opens the date picker; the reminder fires at 10:00 of that day (or the next whole hour today) and
 * the × takes it off. "Сохранить" stays dim while the field is blank.
 */
final class NoteSheet {
    /** The counter shows from this many characters on. */
    private static final int COUNTER_FROM = 150;

    private static final float DIM_ALPHA = 0.4f;
    private static final Locale RU = new Locale("ru");

    interface Listener {
        /** Save the text with the reminder ({@link SaveNoteUseCase#NO_REMINDER} for none). */
        void onSave(String text, long reminderAt, Runnable close);

        void onDelete(Note note);
    }

    private interface DateListener {
        void onPicked(long at);
    }

    private NoteSheet() {}

    /** {@code note} null: a new note. */
    static void show(Context context, String name, @Nullable Note note, Listener listener) {
        BottomSheetDialog dialog = Sheets.open(context, R.layout.sheet_note, true);
        ((TextView) dialog.findViewById(R.id.note_sheet_title))
                .setText(note == null ? R.string.note_sheet_new : R.string.note_sheet_edit);
        ((TextView) dialog.findViewById(R.id.note_sheet_name)).setText(name);

        long[] reminder = {note == null ? SaveNoteUseCase.NO_REMINDER : note.getNotificationDate()};
        Runnable renderReminder = () -> renderReminder(dialog, reminder[0]);
        renderReminder.run();
        dialog.findViewById(R.id.note_sheet_remind)
                .setOnClickListener(
                        v ->
                                pickDate(
                                        context,
                                        at -> {
                                            reminder[0] = at;
                                            renderReminder.run();
                                        }));
        dialog.findViewById(R.id.note_sheet_remind_clear)
                .setOnClickListener(
                        v -> {
                            reminder[0] = SaveNoteUseCase.NO_REMINDER;
                            renderReminder.run();
                        });

        EditText field = dialog.findViewById(R.id.note_sheet_field);
        TextView save = dialog.findViewById(R.id.note_sheet_save);
        field.setFilters(
                new InputFilter[] {new InputFilter.LengthFilter(SaveNoteUseCase.TITLE_MAX_LENGTH)});
        field.addTextChangedListener(
                watcher(context, save, dialog.findViewById(R.id.note_sheet_counter)));
        field.setText(note == null ? "" : note.getTitle());
        field.setSelection(field.length());
        field.requestFocus();

        save.setOnClickListener(
                v -> listener.onSave(field.getText().toString(), reminder[0], dialog::dismiss));
        if (note != null) {
            View delete = dialog.findViewById(R.id.note_sheet_delete);
            delete.setVisibility(View.VISIBLE);
            delete.setOnClickListener(
                    v -> {
                        dialog.dismiss();
                        listener.onDelete(note);
                    });
        }
        dialog.show();
    }

    /** "Сохранить" dims while the field is blank; "180 / 200" shows near the limit. */
    private static TextWatcher watcher(Context context, TextView save, TextView counter) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable text) {
                boolean filled = text.toString().trim().length() > 0;
                save.setEnabled(filled);
                save.setAlpha(filled ? 1f : DIM_ALPHA);
                counter.setVisibility(
                        text.length() >= COUNTER_FROM ? View.VISIBLE : View.INVISIBLE);
                counter.setText(
                        context.getString(
                                R.string.note_counter,
                                text.length(),
                                SaveNoteUseCase.TITLE_MAX_LENGTH));
            }
        };
    }

    /** "Напомнить" in grey, or the bell in hot_orange_text with "Напомню 1 ноября, 10:00" and ×. */
    private static void renderReminder(BottomSheetDialog dialog, long at) {
        Context context = dialog.getContext();
        boolean set = at > 0;
        TextView text = dialog.findViewById(R.id.note_sheet_remind_text);
        String pattern =
                DetailRows.sameYear(at, System.currentTimeMillis())
                        ? "d MMMM, HH:mm"
                        : "d MMMM yyyy, HH:mm";
        text.setText(
                set
                        ? context.getString(
                                R.string.detail_note_reminder_set, DetailRows.ruDate(pattern, at))
                        : context.getString(R.string.note_remind_add));
        int color =
                ContextCompat.getColor(
                        context, set ? R.color.hot_orange_text : R.color.primary_text);
        text.setTextColor(color);
        ((ImageView) dialog.findViewById(R.id.note_sheet_bell))
                .setImageTintList(
                        ColorStateList.valueOf(
                                set
                                        ? color
                                        : ContextCompat.getColor(context, R.color.icon_secondary)));
        dialog.findViewById(R.id.note_sheet_remind)
                .setBackgroundResource(
                        set ? R.drawable.w_closed_plate : R.drawable.w_outline_button);
        dialog.findViewById(R.id.note_sheet_remind_clear)
                .setVisibility(set ? View.VISIBLE : View.GONE);
    }

    /**
     * Date picker from today on, in the W dialog theme and in Russian whatever the phone language
     * (the app speaks only Russian, the framework picker follows the device locale).
     */
    private static void pickDate(Context context, DateListener listener) {
        Configuration russian = new Configuration();
        russian.setLocale(RU);
        ContextThemeWrapper russianContext =
                new ContextThemeWrapper(context, R.style.ThemeOverlay_KeepThem_DatePicker);
        russianContext.applyOverrideConfiguration(russian);
        Calendar today = Calendar.getInstance();
        DatePickerDialog dialog =
                new DatePickerDialog(
                        russianContext,
                        R.style.ThemeOverlay_KeepThem_DatePicker,
                        (picker, year, month, day) ->
                                listener.onPicked(
                                        ReminderScheduler.noteReminderAt(
                                                year,
                                                month,
                                                day,
                                                System.currentTimeMillis(),
                                                TimeZone.getDefault())),
                        today.get(Calendar.YEAR),
                        today.get(Calendar.MONTH),
                        today.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
        hideHeader(dialog);
    }

    /**
     * The picker's header ("Fri, Oct 30") is formatted in the device locale; the calendar already
     * names the month in Russian, so the header goes.
     */
    @SuppressWarnings("DiscouragedApi")
    private static void hideHeader(DatePickerDialog dialog) {
        int id =
                dialog.getContext()
                        .getResources()
                        .getIdentifier("date_picker_header", "id", "android");
        if (id == 0) return;
        View header = dialog.getDatePicker().findViewById(id);
        if (header != null) header.setVisibility(View.GONE);
    }
}
