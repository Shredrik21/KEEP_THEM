package com.example.keepthem.frontend.activity_add_contact;

/**
 * Preset terms of "Напомнить, если не общались" (add sheet v6): "Неделя", "2 Недели", "Месяц". Any
 * other value is the own term on the ruler ({@link ReminderTerm}).
 */
public enum ThresholdPreset {
    WEEK(7),
    TWO_WEEKS(14),
    MONTH(30);

    public final int days;

    ThresholdPreset(int days) {
        this.days = days;
    }

    /** The preset with exactly this many days, or null for an own term. */
    public static ThresholdPreset ofDays(int days) {
        for (ThresholdPreset preset : values()) {
            if (preset.days == days) return preset;
        }
        return null;
    }
}
