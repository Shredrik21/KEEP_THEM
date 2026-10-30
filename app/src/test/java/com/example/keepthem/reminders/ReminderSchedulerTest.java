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

    @Test
    public void noteReminderAt_tenOClockOrTheNextHourForToday() {
        java.util.TimeZone utc = java.util.TimeZone.getTimeZone("UTC");
        long hour = 60L * 60L * 1000L;
        long jan1At0930 = 9L * hour + 30L * 60L * 1000L;
        long jan1At1415 = 14L * hour + 15L * 60L * 1000L;

        assertEquals(10L * hour, ReminderScheduler.noteReminderAt(1970, 0, 1, jan1At0930, utc));
        assertEquals(15L * hour, ReminderScheduler.noteReminderAt(1970, 0, 1, jan1At1415, utc));
        assertEquals(
                24L * hour + 10L * hour,
                ReminderScheduler.noteReminderAt(1970, 0, 2, jan1At1415, utc));
    }

    @Test
    public void noteReminderAt_pickedTimeOfThePickedDay() {
        java.util.TimeZone utc = java.util.TimeZone.getTimeZone("UTC");
        long minute = 60L * 1000L;
        long hour = 60L * minute;
        long jan1At0930 = 9L * hour + 30L * minute;

        assertEquals(
                19L * hour + 45L * minute,
                ReminderScheduler.noteReminderAt(1970, 0, 1, 19 * 60 + 45, jan1At0930, utc));
        assertEquals(
                24L * hour + 8L * hour,
                ReminderScheduler.noteReminderAt(1970, 0, 2, 8 * 60, jan1At0930, utc));
    }

    @Test
    public void noteReminderAt_pickedTimeAlreadyPassedToday_nextWholeHour() {
        java.util.TimeZone utc = java.util.TimeZone.getTimeZone("UTC");
        long minute = 60L * 1000L;
        long hour = 60L * minute;
        long jan1At1415 = 14L * hour + 15L * minute;

        assertEquals(
                15L * hour, ReminderScheduler.noteReminderAt(1970, 0, 1, 9 * 60, jan1At1415, utc));
    }

    @Test
    public void minutesOfDay_readsTheClockOfAMoment() {
        java.util.TimeZone utc = java.util.TimeZone.getTimeZone("UTC");
        long minute = 60L * 1000L;

        assertEquals(19 * 60 + 5, ReminderScheduler.minutesOfDay((19 * 60 + 5) * minute, utc));
    }
}
