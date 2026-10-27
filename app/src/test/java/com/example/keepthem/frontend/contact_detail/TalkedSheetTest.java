package com.example.keepthem.frontend.contact_detail;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * "Поговорили?" asks only after a real trip to the channel app: from 10 s to 2 h (spec, screen 5).
 */
public class TalkedSheetTest {
    private static final long SECOND = 1000L;
    private static final long HOUR = 60L * 60L * SECOND;
    private static final long OPENED = 1_000_000L;

    @Test
    public void quickBounceBack_doesNotAsk() {
        assertFalse(TalkedSheet.shouldAsk(OPENED, OPENED + 9 * SECOND));
    }

    @Test
    public void returnWithinTwoHours_asks() {
        assertTrue(TalkedSheet.shouldAsk(OPENED, OPENED + 10 * SECOND));
        assertTrue(TalkedSheet.shouldAsk(OPENED, OPENED + HOUR));
        assertTrue(TalkedSheet.shouldAsk(OPENED, OPENED + 2 * HOUR));
    }

    @Test
    public void returnMuchLater_doesNotAsk() {
        assertFalse(TalkedSheet.shouldAsk(OPENED, OPENED + 2 * HOUR + SECOND));
    }

    @Test
    public void clockGoingBack_doesNotAsk() {
        assertFalse(TalkedSheet.shouldAsk(OPENED, OPENED - SECOND));
    }
}
