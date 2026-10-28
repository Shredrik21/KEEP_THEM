package com.example.keepthem.reminders;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;

import java.util.ArrayList;
import java.util.List;

/**
 * Daily job at the reminder time: enqueues tomorrow's run, then notifies about contacts whose ring
 * opened since the previous run.
 */
public class CoolingCheckWorker extends Worker {

    public CoolingCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        ReminderSettings settings = ReminderSettings.of(context);
        if (settings.isEnabled()) {
            ReminderScheduler.scheduleNextDay(context, settings.getReminderMinutes());
        }
        // While notifications cannot be shown, keep lastCheck: the cooled contacts are reported
        // as soon as they can be, instead of being skipped forever.
        if (!ReminderNotifier.canPost(context)) return Result.success();
        long now = System.currentTimeMillis();
        long lastCheck = settings.getLastCheck();
        settings.setLastCheck(now);
        if (lastCheck == 0L) return Result.success();
        List<Contact> contacts = new ArrayList<>();
        for (ContactEntity entity :
                KEEP_THEM_DATABASE.getInstance(context).contactDao().getAllContacts()) {
            contacts.add(ContactMapper.toDomain(entity));
        }
        ReminderNotifier.notifyCooled(
                context, CoolingDetector.cooledDown(contacts, lastCheck, now));
        return Result.success();
    }
}
