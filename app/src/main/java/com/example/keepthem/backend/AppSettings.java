package com.example.keepthem.backend;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.keepthem.backend.contact.domain.ContactRules;

/** App preferences that are not about reminders (SharedPreferences {@code app}). */
public final class AppSettings {

    public static final int DEFAULT_THRESHOLD_DAYS = 14;
    private static final String FILE = "app";
    private static final String KEY_DEFAULT_THRESHOLD = "default_threshold_days";
    private static final String KEY_START_MARKS_SINCE = "start_marks_since";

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

    /**
     * Since when new contacts get a marked first entry ({@code Interaction.start}): the first run
     * of the version that writes the mark, kept from then on; {@code now} on that first call.
     * Entries before it are told apart without the mark (see {@code Statistics}).
     */
    public long startMarksSince(long now) {
        long since = prefs.getLong(KEY_START_MARKS_SINCE, -1L);
        if (since >= 0) return since;
        prefs.edit().putLong(KEY_START_MARKS_SINCE, now).apply();
        return now;
    }
}
