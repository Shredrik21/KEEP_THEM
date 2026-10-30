package com.example.keepthem.reminders;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.keepthem.backend.HomeQuotaPrefs;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;
import com.example.keepthem.backend.interaction.data.InteractionMapper;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.usecase.home.DailyQuotaUseCase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

/**
 * Daily job at the reminder time: enqueues tomorrow's run, then names the people of today's Home
 * quota not talked to yet (2026-10-30); a closed quota means no notification.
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
        settings.setLastCheck(now);
        KEEP_THEM_DATABASE database = KEEP_THEM_DATABASE.getInstance(context);
        List<Contact> contacts = new ArrayList<>();
        for (ContactEntity entity : database.contactDao().getAllContacts()) {
            contacts.add(ContactMapper.toDomain(entity));
        }
        List<Interaction> talks = InteractionMapper.toDomain(database.interactionDao().getAll());
        long startOfDay = startOfDay(now);
        List<UUID> quota =
                new DailyQuotaUseCase(HomeQuotaPrefs.of(context))
                        .quotaFor(contacts, talks, now, startOfDay);
        ReminderNotifier.notifyCooled(
                context, CoolingDetector.toRemind(contacts, quota, startOfDay));
        return Result.success();
    }

    /** Local midnight of {@code now}. */
    private static long startOfDay(long now) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(now);
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day.getTimeInMillis();
    }
}
