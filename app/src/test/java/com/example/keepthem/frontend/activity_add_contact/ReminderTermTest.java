package com.example.keepthem.frontend.activity_add_contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.frontend.helpers.RuPlurals;

import org.junit.Test;

public class ReminderTermTest {

    @Test
    public void defaultFromSettings_matchingAPreset_opensOnThatPreset() {
        ReminderTerm term = ReminderTerm.of(14);

        assertEquals(ThresholdPreset.TWO_WEEKS, term.preset());
        assertEquals(14, term.days());
        assertFalse(term.isCustom());
    }

    @Test
    public void defaultFromSettings_notAPreset_opensAsOwnTermWithThoseDays() {
        ReminderTerm term = ReminderTerm.of(21);

        assertTrue(term.isCustom());
        assertEquals(21, term.days());
    }

    @Test
    public void ownTerm_staysOwnEvenOnAPresetsDays() {
        ReminderTerm term = ReminderTerm.custom(30);

        assertTrue(term.isCustom());
        assertEquals(30, term.days());
    }

    @Test
    public void presetTerm_takesThePresetsDays() {
        assertEquals(7, ReminderTerm.preset(ThresholdPreset.WEEK).days());
    }

    @Test
    public void ruler_startsAtTheDefault_pulledIntoTwoToNinety() {
        assertEquals(14, ReminderTerm.onRuler(14));
        assertEquals(ReminderTerm.RULER_MIN, ReminderTerm.onRuler(1));
        assertEquals(ReminderTerm.RULER_MAX, ReminderTerm.onRuler(120));
    }

    /** "21 день", "22 дня", "11 дней", "90 дней" on the value button and over the ruler. */
    @Test
    public void daysWord_followsRussianPlurals() {
        assertEquals(0, RuPlurals.formIndex(21));
        assertEquals(1, RuPlurals.formIndex(22));
        assertEquals(2, RuPlurals.formIndex(11));
        assertEquals(2, RuPlurals.formIndex(12));
        assertEquals(2, RuPlurals.formIndex(90));
        assertEquals(1, RuPlurals.formIndex(2));
    }
}
