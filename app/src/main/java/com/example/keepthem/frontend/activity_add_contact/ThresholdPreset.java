package com.example.keepthem.frontend.activity_add_contact;

/** Day-limit chips of the add-contact sheet (phase 12). Any other value is "custom". */
public enum ThresholdPreset {
    THREE_DAYS(3),
    WEEK(7),
    TWO_WEEKS(14),
    MONTH(30);

    public final int days;

    ThresholdPreset(int days) {
        this.days = days;
    }

    /** The preset with exactly this many days, or null for a custom value. */
    public static ThresholdPreset ofDays(int days) {
        for (ThresholdPreset preset : values()) {
            if (preset.days == days) return preset;
        }
        return null;
    }

    /** A positive number of days from user input, or null if the text is not one. */
    public static Integer parseDays(String text) {
        try {
            int days = Integer.parseInt(text.trim());
            return days > 0 ? days : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
