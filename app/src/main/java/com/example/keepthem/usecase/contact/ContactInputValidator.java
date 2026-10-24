package com.example.keepthem.usecase.contact;

import com.example.keepthem.backend.contact.domain.ContactRules;

/** Checks raw "add contact" form input against {@link ContactRules}. Pure Java, no Android calls. */
public final class ContactInputValidator {

    public static final String NAME_ERROR =
            "Имя: от " + ContactRules.NAME_MIN_LENGTH + " до " + ContactRules.NAME_MAX_LENGTH + " символов";
    public static final String THRESHOLD_DAYS_ERROR =
            "Лимит дней: целое число от "
                    + ContactRules.THRESHOLD_DAYS_MIN
                    + " до "
                    + ContactRules.THRESHOLD_DAYS_MAX;

    private ContactInputValidator() {}

    /** @return an error message, or {@code null} when the input is valid. */
    public static String validate(String name, String thresholdDays) {
        if (!isValidName(name)) return NAME_ERROR;
        if (!isValidThresholdDays(thresholdDays)) return THRESHOLD_DAYS_ERROR;
        return null;
    }

    private static boolean isValidName(String name) {
        return name != null
                && !name.isBlank()
                && name.length() >= ContactRules.NAME_MIN_LENGTH
                && name.length() <= ContactRules.NAME_MAX_LENGTH;
    }

    private static boolean isValidThresholdDays(String thresholdDays) {
        if (thresholdDays == null || thresholdDays.isBlank()) return false;
        int value;
        try {
            value = Integer.parseInt(thresholdDays);
        } catch (NumberFormatException e) {
            return false;
        }
        return value >= ContactRules.THRESHOLD_DAYS_MIN && value <= ContactRules.THRESHOLD_DAYS_MAX;
    }
}
