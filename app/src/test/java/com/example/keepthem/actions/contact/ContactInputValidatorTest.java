package com.example.keepthem.actions.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.keepthem.backend.contact.domain.ContactRules;
import org.junit.Test;

public class ContactInputValidatorTest {

    private static final String VALID_NAME = "Anna";
    private static final String VALID_DAYS = "7";

    @Test
    public void validInput_returnsNoError() {
        assertNull(ContactInputValidator.validate(VALID_NAME, VALID_DAYS));
    }

    @Test
    public void nullName_returnsNameError() {
        assertEquals(
                ContactInputValidator.NAME_ERROR, ContactInputValidator.validate(null, VALID_DAYS));
    }

    @Test
    public void blankName_returnsNameError() {
        assertEquals(
                ContactInputValidator.NAME_ERROR, ContactInputValidator.validate("   ", VALID_DAYS));
    }

    @Test
    public void nameShorterThanMin_returnsNameError() {
        String name = "a".repeat(ContactRules.NAME_MIN_LENGTH - 1);
        assertEquals(
                ContactInputValidator.NAME_ERROR, ContactInputValidator.validate(name, VALID_DAYS));
    }

    @Test
    public void nameLongerThanMax_returnsNameError() {
        String name = "a".repeat(ContactRules.NAME_MAX_LENGTH + 1);
        assertEquals(
                ContactInputValidator.NAME_ERROR, ContactInputValidator.validate(name, VALID_DAYS));
    }

    @Test
    public void nameAtMinAndMaxLength_isAccepted() {
        assertNull(
                ContactInputValidator.validate("a".repeat(ContactRules.NAME_MIN_LENGTH), VALID_DAYS));
        assertNull(
                ContactInputValidator.validate("a".repeat(ContactRules.NAME_MAX_LENGTH), VALID_DAYS));
    }

    @Test
    public void nullThresholdDays_returnsThresholdError() {
        assertEquals(
                ContactInputValidator.THRESHOLD_DAYS_ERROR,
                ContactInputValidator.validate(VALID_NAME, null));
    }

    @Test
    public void blankThresholdDays_returnsThresholdError() {
        assertEquals(
                ContactInputValidator.THRESHOLD_DAYS_ERROR,
                ContactInputValidator.validate(VALID_NAME, " "));
    }

    @Test
    public void nonNumericThresholdDays_returnsThresholdError() {
        assertEquals(
                ContactInputValidator.THRESHOLD_DAYS_ERROR,
                ContactInputValidator.validate(VALID_NAME, "seven"));
    }

    @Test
    public void thresholdDaysOutOfRange_returnsThresholdError() {
        String belowMin = String.valueOf(ContactRules.THRESHOLD_DAYS_MIN - 1);
        String aboveMax = String.valueOf(ContactRules.THRESHOLD_DAYS_MAX + 1);
        assertEquals(
                ContactInputValidator.THRESHOLD_DAYS_ERROR,
                ContactInputValidator.validate(VALID_NAME, belowMin));
        assertEquals(
                ContactInputValidator.THRESHOLD_DAYS_ERROR,
                ContactInputValidator.validate(VALID_NAME, aboveMax));
    }

    @Test
    public void thresholdDaysAtMinAndMax_isAccepted() {
        assertNull(
                ContactInputValidator.validate(
                        VALID_NAME, String.valueOf(ContactRules.THRESHOLD_DAYS_MIN)));
        assertNull(
                ContactInputValidator.validate(
                        VALID_NAME, String.valueOf(ContactRules.THRESHOLD_DAYS_MAX)));
    }
}
