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
}
