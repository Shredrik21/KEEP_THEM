package com.example.keepthem.frontend.helpers;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.keepthem.R;
import com.example.keepthem.backend.note.domain.Note;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Which note reminder Home and Contacts show for a person (spec motion-home-contacts, reminder line
 * and mark): overdue and today's reminders first, the earliest of them, else the nearest future
 * one; that is the earliest reminder the person has. {@code more} counts the others.
 */
public final class ReminderPick {
    private static final long DAY_MS = 24L * 60 * 60 * 1000;
    private static final Locale RU = new Locale("ru");

    /**
     * Who gets the bell mark in a list: picked reminders and the end of the day they were taken.
     */
    public record Marks(Map<UUID, Reminder> byContact, long endOfToday) {
        public static final Marks NONE = new Marks(Map.of(), 0L);

        public boolean isDue(UUID contactId) {
            Reminder reminder = byContact.get(contactId);
            return reminder != null && reminder.isDue(endOfToday);
        }
    }

    /** The note to show and how many other reminders the person has. */
    public record Reminder(Note note, int more) {
        /** Overdue or due today: the person gets the bell mark. */
        public boolean isDue(long endOfToday) {
            return note.getNotificationDate() < endOfToday;
        }
    }

    private ReminderPick() {}

    /** Start of tomorrow in the device time zone: reminders before it are due. */
    public static long endOfToday(long now) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(now);
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        day.add(Calendar.DAY_OF_MONTH, 1);
        return day.getTimeInMillis();
    }

    /** "сегодня", "вчера", else "3 ноября" (and the year when it is not this one). */
    public static String when(Context context, long date, long now) {
        long tomorrow = endOfToday(now);
        long today = tomorrow - DAY_MS;
        if (date >= today && date < tomorrow) return context.getString(R.string.time_today);
        if (date >= today - DAY_MS && date < today) {
            return context.getString(R.string.time_yesterday);
        }
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(date);
        Calendar current = Calendar.getInstance();
        current.setTimeInMillis(now);
        String pattern =
                then.get(Calendar.YEAR) == current.get(Calendar.YEAR) ? "d MMMM" : "d MMMM yyyy";
        return new SimpleDateFormat(pattern, RU).format(then.getTime());
    }

    /** One reminder per contact from {@code notes}; notes without a reminder are skipped. */
    public static Map<UUID, Reminder> byContact(@Nullable List<Note> notes) {
        Map<UUID, Reminder> picked = new HashMap<>();
        if (notes == null) return picked;
        for (Note note : notes) {
            if (note.getNotificationDate() <= 0) continue;
            Reminder current = picked.get(note.getContactId());
            if (current == null) {
                picked.put(note.getContactId(), new Reminder(note, 0));
            } else if (note.getNotificationDate() < current.note().getNotificationDate()) {
                picked.put(note.getContactId(), new Reminder(note, current.more() + 1));
            } else {
                picked.put(note.getContactId(), new Reminder(current.note(), current.more() + 1));
            }
        }
        return picked;
    }
}
