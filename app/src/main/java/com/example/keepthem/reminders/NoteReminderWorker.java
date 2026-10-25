package com.example.keepthem.reminders;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;

import java.util.UUID;

/** One-time job at a note's {@code notification_date}. */
public class NoteReminderWorker extends Worker {

    static final String KEY_CONTACT_ID = "contactId";
    static final String KEY_NOTE_ID = "noteId";
    static final String KEY_TITLE = "title";

    public NoteReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        String contactId = getInputData().getString(KEY_CONTACT_ID);
        String noteId = getInputData().getString(KEY_NOTE_ID);
        String title = getInputData().getString(KEY_TITLE);
        if (contactId == null || noteId == null || title == null) return Result.failure();
        // The note or its contact may have been deleted after the reminder was scheduled.
        if (KEEP_THEM_DATABASE.getInstance(getApplicationContext()).noteDao().countById(UUID.fromString(noteId)) == 0) {
            return Result.success();
        }
        ReminderNotifier.notifyNote(getApplicationContext(), UUID.fromString(contactId), noteId, title);
        return Result.success();
    }
}
