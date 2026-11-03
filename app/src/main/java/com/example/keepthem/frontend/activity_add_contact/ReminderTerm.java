package com.example.keepthem.frontend.activity_add_contact;

import androidx.annotation.Nullable;

/**
 * The term picked in "Напомнить, если не общались": a preset or an own number of days. The own term
 * is set on a ruler of {@link #RULER_MIN}–{@link #RULER_MAX} days; a default from Settings outside
 * the ruler is kept as is until the ruler is moved.
 */
public record ReminderTerm(@Nullable ThresholdPreset preset, int days) {
    public static final int RULER_MIN = 2;
    public static final int RULER_MAX = 90;

    /** The sheet opens on the default limit from Settings: its preset, else an own term. */
    public static ReminderTerm of(int days) {
        return new ReminderTerm(ThresholdPreset.ofDays(days), days);
    }

    public static ReminderTerm preset(ThresholdPreset preset) {
        return new ReminderTerm(preset, preset.days);
    }

    /** An own term from the ruler, even when it equals a preset's days. */
    public static ReminderTerm custom(int days) {
        return new ReminderTerm(null, days);
    }

    public boolean isCustom() {
        return preset == null;
    }

    /** Where the ruler stands for {@code days}: pulled into the ruler's range. */
    public static int onRuler(int days) {
        return Math.max(RULER_MIN, Math.min(RULER_MAX, days));
    }
}
