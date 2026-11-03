package com.example.keepthem.frontend.activity_add_contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ThresholdPresetTest {

    @Test
    public void presetsAreWeekTwoWeeksAndMonth() {
        assertEquals(3, ThresholdPreset.values().length);
        assertEquals(7, ThresholdPreset.WEEK.days);
        assertEquals(14, ThresholdPreset.TWO_WEEKS.days);
        assertEquals(30, ThresholdPreset.MONTH.days);
    }

    @Test
    public void ofDaysFindsMatchingPreset() {
        assertEquals(ThresholdPreset.WEEK, ThresholdPreset.ofDays(7));
        assertEquals(ThresholdPreset.TWO_WEEKS, ThresholdPreset.ofDays(14));
        assertEquals(ThresholdPreset.MONTH, ThresholdPreset.ofDays(30));
    }

    @Test
    public void ofDaysReturnsNullForOwnTerm() {
        assertNull(ThresholdPreset.ofDays(3));
        assertNull(ThresholdPreset.ofDays(21));
        assertNull(ThresholdPreset.ofDays(0));
    }
}
