package com.example.keepthem.reminders;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.keepthem.backend.note.domain.Note;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/** Enqueues WorkManager jobs: the daily cooling check and one job per note reminder. */
public final class ReminderScheduler {

    /**
     * Periodic job of phase 6 (every 6/12/24 hours from its first run). It kept its old phase with
     * the KEEP policy, so the "daily" reminder came at noon; it is cancelled on every schedule.
     */
    static final String LEGACY_PERIODIC_WORK = "cooling-check";

    /** One-time job at the reminder time; each run enqueues the next day's. */
    static final String DAILY_WORK = "daily-reminder";

    static final String NOTE_WORK_PREFIX = "note-";

    /** Tag of every note reminder of one contact, so deleting the contact cancels them all. */
    static final String CONTACT_TAG_PREFIX = "contact-notes-";

    /** Note reminders fire at this hour of the picked day. */
    public static final int NOTE_REMINDER_HOUR = 10;

    private static final long HOUR_MS = 60L * 60L * 1000L;

    private ReminderScheduler() {}

    /**
     * One cooling check at the next {@code minutesOfDay} (19:00 by default), as a one-time job: a
     * periodic job drifts and keeps its old phase. Idempotent at app start (KEEP); {@code replace}
     * is used when the user changes the time or turns reminders on.
     */
    public static void scheduleDaily(Context context, int minutesOfDay, boolean replace) {
        WorkManager work = WorkManager.getInstance(context);
        work.cancelUniqueWork(LEGACY_PERIODIC_WORK);
        work.enqueueUniqueWork(
                DAILY_WORK,
                replace ? ExistingWorkPolicy.REPLACE : ExistingWorkPolicy.KEEP,
                dailyRequest(minutesOfDay));
    }

    /**
     * From the running daily job: tomorrow's run is appended after it (REPLACE would cancel the job
     * that is still running).
     */
    static void scheduleNextDay(Context context, int minutesOfDay) {
        WorkManager.getInstance(context)
                .enqueueUniqueWork(
                        DAILY_WORK,
                        ExistingWorkPolicy.APPEND_OR_REPLACE,
                        dailyRequest(minutesOfDay));
    }

    private static OneTimeWorkRequest dailyRequest(int minutesOfDay) {
        long delay =
                delayUntilDaily(minutesOfDay, System.currentTimeMillis(), TimeZone.getDefault());
        return new OneTimeWorkRequest.Builder(CoolingCheckWorker.class)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build();
    }

    /** Reminders turned off: no daily check, the old periodic one included. */
    public static void cancelPeriodic(Context context) {
        WorkManager work = WorkManager.getInstance(context);
        work.cancelUniqueWork(DAILY_WORK);
        work.cancelUniqueWork(LEGACY_PERIODIC_WORK);
    }

    /** Schedules (or replaces) the reminder of a note; a past or empty date cancels it. */
    public static void scheduleNote(Context context, Note note, long now) {
        long delay = delayUntil(note.getNotificationDate(), now);
        if (delay < 0) {
            cancelNote(context, note.getId().toString());
            return;
        }
        Data input =
                new Data.Builder()
                        .putString(
                                NoteReminderWorker.KEY_CONTACT_ID, note.getContactId().toString())
                        .putString(NoteReminderWorker.KEY_NOTE_ID, note.getId().toString())
                        .putString(NoteReminderWorker.KEY_TITLE, note.getTitle())
                        .build();
        OneTimeWorkRequest request =
                new OneTimeWorkRequest.Builder(NoteReminderWorker.class)
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .setInputData(input)
                        .addTag(CONTACT_TAG_PREFIX + note.getContactId())
                        .build();
        WorkManager.getInstance(context)
                .enqueueUniqueWork(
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
                                    com.example
                                            .keepthem
                                            .backend
                                            .database
                                            .KEEP_THEM_DATABASE
                                            .getInstance(app)
                                            .noteDao()
                                            .getUpcoming(now)) {
                                scheduleNote(
                                        app,
                                        com.example.keepthem.backend.note.data.NoteMapper.toDomain(
                                                entity),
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
        return noteReminderAt(year, month, day, NOTE_REMINDER_HOUR * 60, now, zone);
    }

    /**
     * A note reminder at the picked day and time ({@code minutesOfDay}, e.g. 19 * 60 + 30); a time
     * of today that has passed moves to the next whole hour, so the reminder is never lost.
     */
    public static long noteReminderAt(
            int year, int month, int day, int minutesOfDay, long now, TimeZone zone) {
        Calendar at = Calendar.getInstance(zone);
        at.clear();
        at.set(year, month, day, minutesOfDay / 60, minutesOfDay % 60, 0);
        if (at.getTimeInMillis() > now) return at.getTimeInMillis();
        return (now / HOUR_MS + 1) * HOUR_MS;
    }

    /** Hours and minutes of {@code at} as minutes since midnight in {@code zone}. */
    public static int minutesOfDay(long at, TimeZone zone) {
        Calendar time = Calendar.getInstance(zone);
        time.setTimeInMillis(at);
        return time.get(Calendar.HOUR_OF_DAY) * 60 + time.get(Calendar.MINUTE);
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
