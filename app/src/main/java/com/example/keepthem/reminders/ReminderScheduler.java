package com.example.keepthem.reminders;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.keepthem.backend.note.domain.Note;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/** Enqueues WorkManager jobs: the daily cooling check and one job per note reminder. */
public final class ReminderScheduler {

    static final String PERIODIC_WORK = "cooling-check";
    static final String NOTE_WORK_PREFIX = "note-";
    /** Tag of every note reminder of one contact, so deleting the contact cancels them all. */
    static final String CONTACT_TAG_PREFIX = "contact-notes-";
    /** Note reminders fire at this hour of the picked day. */
    public static final int NOTE_REMINDER_HOUR = 10;
    private static final long HOUR_MS = 60L * 60L * 1000L;

    private ReminderScheduler() {}

    /**
     * One cooling check a day at {@code minutesOfDay} (no quiet hours: there is one reminder).
     * Idempotent; {@code replace} is used when the user changes the time in settings.
     */
    public static void scheduleDaily(Context context, int minutesOfDay, boolean replace) {
        long delay = delayUntilDaily(minutesOfDay, System.currentTimeMillis(), TimeZone.getDefault());
        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(CoolingCheckWorker.class, 1, TimeUnit.DAYS)
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK,
                replace ? ExistingPeriodicWorkPolicy.UPDATE : ExistingPeriodicWorkPolicy.KEEP,
                request);
    }

    public static void cancelPeriodic(Context context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK);
    }

    /** Schedules (or replaces) the reminder of a note; a past or empty date cancels it. */
    public static void scheduleNote(Context context, Note note, long now) {
        long delay = delayUntil(note.getNotificationDate(), now);
        if (delay < 0) {
            cancelNote(context, note.getId().toString());
            return;
        }
        Data input = new Data.Builder()
                .putString(NoteReminderWorker.KEY_CONTACT_ID, note.getContactId().toString())
                .putString(NoteReminderWorker.KEY_NOTE_ID, note.getId().toString())
                .putString(NoteReminderWorker.KEY_TITLE, note.getTitle())
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(NoteReminderWorker.class)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .addTag(CONTACT_TAG_PREFIX + note.getContactId())
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(
                NOTE_WORK_PREFIX + note.getId(), ExistingWorkPolicy.REPLACE, request);
    }

    /**
     * After reminders are turned on or the permission is granted: the daily check and every note
     * reminder still ahead are scheduled again (off the main thread).
     */
    public static void rescheduleAll(Context context) {
        Context app = context.getApplicationContext();
        new Thread(
                        () -> {
                            ReminderSettings settings = ReminderSettings.of(app);
                            if (!settings.isEnabled()) return;
                            scheduleDaily(app, settings.getReminderMinutes(), true);
                            long now = System.currentTimeMillis();
                            for (com.example.keepthem.backend.note.data.NoteEntity entity :
                                    com.example.keepthem.backend.database.KEEP_THEM_DATABASE.getInstance(app)
                                            .noteDao()
                                            .getUpcoming(now)) {
                                scheduleNote(
                                        app,
                                        com.example.keepthem.backend.note.data.NoteMapper.toDomain(entity),
                                        now);
                            }
                        },
                        "reschedule-reminders")
                .start();
    }

    /** Cancels every note reminder of a deleted contact. */
    public static void cancelContactNotes(Context context, java.util.UUID contactId) {
        WorkManager.getInstance(context).cancelAllWorkByTag(CONTACT_TAG_PREFIX + contactId);
    }

    /**
     * When a note reminder for the picked day fires: at {@link #NOTE_REMINDER_HOUR}:00, or, when
     * that time of today has passed, at the next whole hour, so a reminder for today is never lost.
     */
    public static long noteReminderAt(int year, int month, int day, long now, TimeZone zone) {
        Calendar at = Calendar.getInstance(zone);
        at.clear();
        at.set(year, month, day, NOTE_REMINDER_HOUR, 0, 0);
        if (at.getTimeInMillis() > now) return at.getTimeInMillis();
        return (now / HOUR_MS + 1) * HOUR_MS;
    }

    public static void cancelNote(Context context, String noteId) {
        WorkManager.getInstance(context).cancelUniqueWork(NOTE_WORK_PREFIX + noteId);
    }

    /** Milliseconds from {@code now} to the next {@code minutesOfDay} in {@code zone}. */
    static long delayUntilDaily(int minutesOfDay, long now, TimeZone zone) {
        Calendar next = Calendar.getInstance(zone);
        next.setTimeInMillis(now);
        next.set(Calendar.HOUR_OF_DAY, minutesOfDay / 60);
        next.set(Calendar.MINUTE, minutesOfDay % 60);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= now) next.add(Calendar.DAY_OF_YEAR, 1);
        return next.getTimeInMillis() - now;
    }

    /** Milliseconds until {@code target}; -1 when there is no reminder or it is in the past. */
    static long delayUntil(long target, long now) {
        if (target <= 0 || target <= now) return -1;
        return target - now;
    }
}
