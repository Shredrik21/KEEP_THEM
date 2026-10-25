package com.example.keepthem.backend;

import android.app.Application;

import com.example.keepthem.di.AppContainer;
import com.example.keepthem.reminders.ReminderNotifier;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.reminders.ReminderSettings;

public class KEEP_THEM_APP extends Application {
    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
        ReminderNotifier.createChannel(this);
        ReminderSettings settings = ReminderSettings.of(this);
        if (settings.isEnabled()) {
            ReminderScheduler.scheduleDaily(this, settings.getReminderMinutes(), false);
        }
    }

    public AppContainer getContainer() {
        return container;
    }
}
