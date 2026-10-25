package com.example.keepthem.reminders;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ReminderSchedulerTest {
    @Test
    public void delayUntil_futureDate() {
        assertEquals(5_000L, ReminderScheduler.delayUntil(15_000L, 10_000L));
    }

    @Test
    public void delayUntil_noReminderOrPast() {
        assertEquals(-1L, ReminderScheduler.delayUntil(0L, 10_000L));
        assertEquals(-1L, ReminderScheduler.delayUntil(9_000L, 10_000L));
    }

    @Test
    public void delayUntilDaily_laterTodayOrTomorrow() {
        java.util.TimeZone utc = java.util.TimeZone.getTimeZone("UTC");
        long hour = 60L * 60L * 1000L;
        long tenAm = 10L * hour;

        assertEquals(9L * hour, ReminderScheduler.delayUntilDaily(19 * 60, tenAm, utc));
        assertEquals(23L * hour, ReminderScheduler.delayUntilDaily(9 * 60, tenAm, utc));
        assertEquals(24L * hour, ReminderScheduler.delayUntilDaily(10 * 60, tenAm, utc));
    }
}
