package com.example.keepthem.frontend.contact_detail;

import static org.junit.Assert.assertEquals;

import com.example.keepthem.R;

import org.junit.Test;

/** "Раз в неделю" / "Раз в N дней": the rhythm line of closed rows and the contact card. */
public class RhythmTest {

    @Test
    public void commonLimits_haveTheirOwnWords() {
        assertEquals(R.string.w_rhythm_daily, Rhythm.fixedText(1));
        assertEquals(R.string.w_rhythm_week, Rhythm.fixedText(7));
        assertEquals(R.string.w_rhythm_two_weeks, Rhythm.fixedText(14));
        assertEquals(R.string.w_rhythm_month, Rhythm.fixedText(30));
    }

    @Test
    public void otherLimits_fallBackToDayCount() {
        assertEquals(Rhythm.NO_FIXED_TEXT, Rhythm.fixedText(3));
        assertEquals(Rhythm.NO_FIXED_TEXT, Rhythm.fixedText(5));
        assertEquals(Rhythm.NO_FIXED_TEXT, Rhythm.fixedText(21));
    }
}
