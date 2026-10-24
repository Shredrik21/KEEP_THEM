package com.example.keepthem.reminders;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.domain.Contact;

import java.util.List;

import org.junit.Test;

public class CoolingDetectorTest {
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final long NOW = 1000 * DAY;

    @Test
    public void reportsContactThatBecameChillySinceLastCheck() {
        // 10-day limit, last contact 6.5 days ago: WARM half a day ago, CHILLY now.
        Contact anna = Contact.create("Anna", 10, NOW - 13 * DAY / 2);
        assertEquals(List.of(anna), CoolingDetector.cooledDown(List.of(anna), NOW - DAY, NOW));
    }

    @Test
    public void reportsContactThatBecameCold() {
        Contact bob = Contact.create("Bob", 2, NOW - 2 * DAY - 1);
        assertEquals(List.of(bob), CoolingDetector.cooledDown(List.of(bob), NOW - DAY / 2, NOW));
    }

    @Test
    public void skipsContactAlreadyColdAtLastCheck() {
        Contact old = Contact.create("Old", 1, NOW - 30 * DAY);
        assertTrue(CoolingDetector.cooledDown(List.of(old), NOW - DAY, NOW).isEmpty());
    }

    @Test
    public void skipsContactThatOnlyBecameWarm() {
        Contact warm = Contact.create("Warm", 10, NOW - 2 * DAY - DAY / 2);
        assertTrue(CoolingDetector.cooledDown(List.of(warm), NOW - DAY, NOW).isEmpty());
    }

    @Test
    public void handlesNullList() {
        assertTrue(CoolingDetector.cooledDown(null, 0, NOW).isEmpty());
    }
}
