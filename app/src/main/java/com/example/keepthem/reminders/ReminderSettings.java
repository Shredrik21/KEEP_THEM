package com.example.keepthem.reminders;

import android.content.Context;
import android.content.SharedPreferences;

/** Reminder preferences and the time of the last cooling check (SharedPreferences). */
public final class ReminderSettings {

    private static final String FILE = "reminders";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_REMINDER_MINUTES = "reminder_minutes";
    /** 19:00, minutes after midnight. */
    public static final int DEFAULT_REMINDER_MINUTES = 19 * 60;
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

    /** Time of the daily reminder, minutes after midnight. */
    public int getReminderMinutes() {
        return prefs.getInt(KEY_REMINDER_MINUTES, DEFAULT_REMINDER_MINUTES);
    }

    public void setReminderMinutes(int minutes) {
        prefs.edit().putInt(KEY_REMINDER_MINUTES, minutes).apply();
    }

    /** 0 before the first check. */
    public long getLastCheck() {
        return prefs.getLong(KEY_LAST_CHECK, 0L);
    }

    public void setLastCheck(long time) {
        prefs.edit().putLong(KEY_LAST_CHECK, time).apply();
    }
}
