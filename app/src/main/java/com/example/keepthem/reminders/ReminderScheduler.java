package com.example.keepthem.reminders;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.keepthem.backend.note.domain.Note;

import java.util.concurrent.TimeUnit;

/** Enqueues WorkManager jobs: the periodic cooling check and one job per note reminder. */
public final class ReminderScheduler {

    static final String PERIODIC_WORK = "cooling-check";
    static final String NOTE_WORK_PREFIX = "note-";
    public static final long DEFAULT_PERIOD_HOURS = 12;

    private ReminderScheduler() {}

    /** Idempotent; {@code replace} is used when the user changes the period in settings. */
    public static void schedulePeriodic(Context context, long periodHours, boolean replace) {
        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(CoolingCheckWorker.class, periodHours, TimeUnit.HOURS)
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
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(
                NOTE_WORK_PREFIX + note.getId(), ExistingWorkPolicy.REPLACE, request);
    }

    public static void cancelNote(Context context, String noteId) {
        WorkManager.getInstance(context).cancelUniqueWork(NOTE_WORK_PREFIX + noteId);
    }

    /** Milliseconds until {@code target}; -1 when there is no reminder or it is in the past. */
    static long delayUntil(long target, long now) {
        if (target <= 0 || target <= now) return -1;
        return target - now;
    }
}
