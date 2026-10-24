package com.example.keepthem.reminders;

import android.content.Context;
import android.content.SharedPreferences;

/** Reminder preferences and the time of the last cooling check (SharedPreferences). */
public final class ReminderSettings {

    private static final String FILE = "reminders";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_PERIOD_HOURS = "period_hours";
    private static final String KEY_LAST_CHECK = "last_check";

    private final SharedPreferences prefs;

    private ReminderSettings(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    public static ReminderSettings of(Context context) {
        return new ReminderSettings(
                context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE));
    }

    public boolean isEnabled() {
        return prefs.getBoolean(KEY_ENABLED, true);
    }

    public void setEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public long getPeriodHours() {
        return prefs.getLong(KEY_PERIOD_HOURS, ReminderScheduler.DEFAULT_PERIOD_HOURS);
    }

    public void setPeriodHours(long hours) {
        prefs.edit().putLong(KEY_PERIOD_HOURS, hours).apply();
    }

    /** 0 before the first check. */
    public long getLastCheck() {
        return prefs.getLong(KEY_LAST_CHECK, 0L);
    }

    public void setLastCheck(long time) {
        prefs.edit().putLong(KEY_LAST_CHECK, time).apply();
    }
}
