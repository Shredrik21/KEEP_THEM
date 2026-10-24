package com.example.keepthem.frontend.activity_add_contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ThresholdPresetTest {

    @Test
    public void presetsCoverThreeDaysToMonth() {
        assertEquals(3, ThresholdPreset.THREE_DAYS.days);
        assertEquals(7, ThresholdPreset.WEEK.days);
        assertEquals(14, ThresholdPreset.TWO_WEEKS.days);
        assertEquals(30, ThresholdPreset.MONTH.days);
    }

    @Test
    public void ofDaysFindsMatchingPreset() {
        assertEquals(ThresholdPreset.WEEK, ThresholdPreset.ofDays(7));
        assertEquals(ThresholdPreset.MONTH, ThresholdPreset.ofDays(30));
    }

    @Test
    public void ofDaysReturnsNullForCustomValue() {
        assertNull(ThresholdPreset.ofDays(5));
        assertNull(ThresholdPreset.ofDays(0));
    }

    @Test
    public void parseDaysReadsPositiveNumbersOnly() {
        assertEquals(Integer.valueOf(12), ThresholdPreset.parseDays(" 12 "));
        assertNull(ThresholdPreset.parseDays(""));
        assertNull(ThresholdPreset.parseDays("abc"));
        assertNull(ThresholdPreset.parseDays("-3"));
    }
}
