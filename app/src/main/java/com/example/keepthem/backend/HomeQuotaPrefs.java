package com.example.keepthem.backend;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.example.keepthem.usecase.home.DailyQuotaUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Today's Home quota in SharedPreferences {@code home_quota} (ADR-22). */
public final class HomeQuotaPrefs implements DailyQuotaUseCase.Store {
    private static final String FILE = "home_quota";
    private static final String KEY_DAY = "day";
    private static final String KEY_IDS = "ids";
    private static final String SEPARATOR = ",";

    private final SharedPreferences prefs;

    private HomeQuotaPrefs(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    public static HomeQuotaPrefs of(Context context) {
        return new HomeQuotaPrefs(
                context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE));
    }

    @Nullable
    @Override
    public DailyQuotaUseCase.Saved load() {
        if (!prefs.contains(KEY_DAY)) return null;
        return new DailyQuotaUseCase.Saved(
                prefs.getLong(KEY_DAY, 0L), parse(prefs.getString(KEY_IDS, "")));
    }

    @Override
    public void save(DailyQuotaUseCase.Saved saved) {
        List<String> ids = new ArrayList<>();
        for (UUID id : saved.ids()) ids.add(id.toString());
        prefs.edit()
                .putLong(KEY_DAY, saved.day())
                .putString(KEY_IDS, String.join(SEPARATOR, ids))
                .apply();
    }

    /** Skips anything that is not a UUID. */
    static List<UUID> parse(@Nullable String joined) {
        List<UUID> ids = new ArrayList<>();
        if (joined == null || joined.isEmpty()) return ids;
        for (String part : joined.split(SEPARATOR)) {
            try {
                ids.add(UUID.fromString(part.trim()));
            } catch (IllegalArgumentException ignored) {
                // a broken entry only loses that one person for the day
            }
        }
        return ids;
    }
}
