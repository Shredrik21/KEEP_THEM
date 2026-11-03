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
import androidx.fragment.app.FragmentManager;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.frontend.helpers.Sheets;
import com.example.keepthem.frontend.helpers.StatusTheme;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.reminders.ReminderSettings;
import com.example.keepthem.usecase.note.SaveNoteUseCase;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;

/**
 * Note editor (2026-10-30) of the contact card and of the add-contact form: a W sheet with a
 * multi-line field, the reminder and the main button. Without a reminder it offers "Завтра", "Через
 * неделю" (at the time of the daily reminder from Settings) and "Выбрать день и время"; with one it
 * shows the warm pill "Напомню 31 октября, 19:00" — a tap changes it, × takes it off. "Сохранить"
 * stays dim while the field is blank.
 */
public final class NoteSheet {
    /** The counter shows from this many characters on. */
    private static final int COUNTER_FROM = 150;

    private static final float DIM_ALPHA = 0.4f;
    private static final Locale RU = new Locale("ru");
    private static final int WEEK_DAYS = 7;
    private static final String TIME_PICKER_TAG = "note_time";

    /** What the editor gives back. */
    public interface Listener {
        /** Save the text with the reminder ({@link SaveNoteUseCase#NO_REMINDER} for none). */
        void onSave(String text, long reminderAt, Runnable close);

        /** "Удалить заметку", shown only when an existing note is edited. */
        void onDelete();
    }

    private interface DateListener {
        void onPicked(int year, int month, int day);
    }

    private NoteSheet() {}

    /**
     * {@code text} null: a new note; else the note being edited, with its {@code reminderAt} (0 for
     * none).
     */
    public static void show(
            Context context,
            FragmentManager fragments,
            String name,
            @Nullable String text,
            long reminderAt,
            Listener listener) {
        BottomSheetDialog dialog = Sheets.open(context, R.layout.sheet_note, true);
        boolean editing = text != null;
        ((TextView) dialog.findViewById(R.id.note_sheet_title))
                .setText(editing ? R.string.note_sheet_edit : R.string.note_sheet_new);
        TextView who = dialog.findViewById(R.id.note_sheet_name);
        who.setText(name);
        who.setVisibility(name == null || name.isBlank() ? View.GONE : View.VISIBLE);

        long[] reminder = {Math.max(0L, reminderAt)};
        Runnable render = () -> renderReminder(dialog, reminder[0]);
        Runnable pick =
                () ->
                        pickDateAndTime(
                                context,
                                fragments,
                                reminder[0],
                                at -> {
                                    reminder[0] = at;
                                    render.run();
                                });
        dialog.findViewById(R.id.note_sheet_remind).setOnClickListener(v -> pick.run());
        dialog.findViewById(R.id.note_sheet_pick).setOnClickListener(v -> pick.run());
        dialog.findViewById(R.id.note_sheet_tomorrow)
                .setOnClickListener(
                        v -> {
                            reminder[0] = inDays(context, 1);
                            render.run();
                        });
        dialog.findViewById(R.id.note_sheet_week)
                .setOnClickListener(
                        v -> {
                            reminder[0] = inDays(context, WEEK_DAYS);
                            render.run();
                        });
        dialog.findViewById(R.id.note_sheet_remind_clear)
                .setOnClickListener(
                        v -> {
                            reminder[0] = SaveNoteUseCase.NO_REMINDER;
                            render.run();
                        });
        render.run();

        EditText field = dialog.findViewById(R.id.note_sheet_field);
        TextView save = dialog.findViewById(R.id.note_sheet_save);
        field.setFilters(
                new InputFilter[] {new InputFilter.LengthFilter(SaveNoteUseCase.TITLE_MAX_LENGTH)});
        field.addTextChangedListener(
                watcher(context, save, dialog.findViewById(R.id.note_sheet_counter)));
        field.setText(editing ? text : "");
        field.setSelection(field.length());
        field.requestFocus();

        save.setOnClickListener(
                v -> listener.onSave(field.getText().toString(), reminder[0], dialog::dismiss));
        if (editing) {
            View delete = dialog.findViewById(R.id.note_sheet_delete);
            delete.setVisibility(View.VISIBLE);
            delete.setOnClickListener(
                    v -> {
                        dialog.dismiss();
                        listener.onDelete();
                    });
        }
        dialog.show();
    }

    /**
     * A note card of the add-contact form, the same as on the contact card, painted warm (a new
     * contact starts with a closed ring); its "⋯" button is the tag {@link #CARD_MORE_TAG}.
     */
    public static View card(Context context, String text, long reminderAt) {
        Note draft = Note.create(UUID.randomUUID(), text, null, Math.max(0L, reminderAt));
        View card = DetailRows.noteCard(context, draft);
        DetailRows.paint(card, StatusTheme.of(context, ConnectionStatus.HOT));
        return card;
    }

    /** Tag of the "⋯" button inside {@link #card}. */
    public static final String CARD_MORE_TAG = DetailRows.MORE_TAG;

    /** "Напомню 1 ноября, 19:00" with the year when it is not this one. */
    public static String reminderText(Context context, long at) {
        String pattern =
                DetailRows.sameYear(at, System.currentTimeMillis())
                        ? "d MMMM, HH:mm"
                        : "d MMMM yyyy, HH:mm";
        return context.getString(R.string.detail_note_reminder_set, DetailRows.ruDate(pattern, at));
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
                counter.setVisibility(text.length() >= COUNTER_FROM ? View.VISIBLE : View.GONE);
                counter.setText(
                        context.getString(
                                R.string.note_counter,
                                text.length(),
                                SaveNoteUseCase.TITLE_MAX_LENGTH));
            }
        };
    }

    /** Quick choices without a reminder; the warm pill with × with one. */
    private static void renderReminder(BottomSheetDialog dialog, long at) {
        boolean set = at > 0;
        dialog.findViewById(R.id.note_sheet_quick).setVisibility(set ? View.GONE : View.VISIBLE);
        dialog.findViewById(R.id.note_sheet_remind).setVisibility(set ? View.VISIBLE : View.GONE);
        if (!set) return;
        Context context = dialog.getContext();
        ((TextView) dialog.findViewById(R.id.note_sheet_remind_text))
                .setText(reminderText(context, at));
        ((ImageView) dialog.findViewById(R.id.note_sheet_bell))
                .setImageTintList(
                        ColorStateList.valueOf(
                                ContextCompat.getColor(context, R.color.hot_orange_text)));
    }

    /** {@code days} from today at the daily reminder time from Settings. */
    private static long inDays(Context context, int days) {
        Calendar day = Calendar.getInstance();
        day.add(Calendar.DAY_OF_YEAR, days);
        return ReminderScheduler.noteReminderAt(
                day.get(Calendar.YEAR),
                day.get(Calendar.MONTH),
                day.get(Calendar.DAY_OF_MONTH),
                ReminderSettings.of(context).getReminderMinutes(),
                System.currentTimeMillis(),
                TimeZone.getDefault());
    }

    /**
     * Day, then hours and minutes: the time starts at the current reminder's time, else at the
     * daily reminder time from Settings.
     */
    public static void pickDateAndTime(
            Context context, FragmentManager fragments, long current, LongListener listener) {
        int startMinutes =
                current > 0
                        ? ReminderScheduler.minutesOfDay(current, TimeZone.getDefault())
                        : ReminderSettings.of(context).getReminderMinutes();
        pickDate(
                context,
                current,
                (year, month, day) -> {
                    MaterialTimePicker picker =
                            new MaterialTimePicker.Builder()
                                    .setTimeFormat(TimeFormat.CLOCK_24H)
                                    .setHour(startMinutes / 60)
                                    .setMinute(startMinutes % 60)
                                    .setTitleText(R.string.note_time_title)
                                    .build();
                    picker.addOnPositiveButtonClickListener(
                            v ->
                                    listener.onPicked(
                                            ReminderScheduler.noteReminderAt(
                                                    year,
                                                    month,
                                                    day,
                                                    picker.getHour() * 60 + picker.getMinute(),
                                                    System.currentTimeMillis(),
                                                    TimeZone.getDefault())));
                    picker.show(fragments, TIME_PICKER_TAG);
                });
    }

    /** A reminder time was picked. */
    public interface LongListener {
        void onPicked(long at);
    }

    /**
     * Date picker from today on, in the W dialog theme and in Russian whatever the phone language
     * (the app speaks only Russian, the framework picker follows the device locale).
     */
    private static void pickDate(Context context, long current, DateListener listener) {
        Configuration russian = new Configuration();
        russian.setLocale(RU);
        ContextThemeWrapper russianContext =
                new ContextThemeWrapper(context, R.style.ThemeOverlay_KeepThem_DatePicker);
        russianContext.applyOverrideConfiguration(russian);
        Calendar start = Calendar.getInstance();
        if (current > System.currentTimeMillis()) start.setTimeInMillis(current);
        DatePickerDialog dialog =
                new DatePickerDialog(
                        russianContext,
                        R.style.ThemeOverlay_KeepThem_DatePicker,
                        (picker, year, month, day) -> listener.onPicked(year, month, day),
                        start.get(Calendar.YEAR),
                        start.get(Calendar.MONTH),
                        start.get(Calendar.DAY_OF_MONTH));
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
