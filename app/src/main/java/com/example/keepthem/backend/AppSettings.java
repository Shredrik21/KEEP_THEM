package com.example.keepthem.backend;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.keepthem.backend.contact.domain.ContactRules;

/** App preferences that are not about reminders (SharedPreferences {@code app}). */
public final class AppSettings {

    public static final int DEFAULT_THRESHOLD_DAYS = 14;
    private static final String FILE = "app";
    private static final String KEY_DEFAULT_THRESHOLD = "default_threshold_days";

    private final SharedPreferences prefs;

    private AppSettings(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    public static AppSettings of(Context context) {
        return new AppSettings(
                context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE));
    }

    public int getDefaultThresholdDays() {
        return prefs.getInt(KEY_DEFAULT_THRESHOLD, DEFAULT_THRESHOLD_DAYS);
    }

    /** Ignores values below {@link ContactRules#THRESHOLD_DAYS_MIN}. */
    public void setDefaultThresholdDays(int days) {
        if (days < ContactRules.THRESHOLD_DAYS_MIN) return;
        prefs.edit().putInt(KEY_DEFAULT_THRESHOLD, days).apply();
    }
}
