package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.List;

import org.junit.Test;

public class WelcomeMessagesTest {
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final long NOW = 1000 * DAY;

    private static StatusCounts counts(Contact... contacts) {
        return StatusCounts.of(List.of(contacts), NOW);
    }

    @Test
    public void emptyListInvitesToAdd() {
        assertEquals(R.string.welcome_empty, WelcomeMessages.pick(StatusCounts.empty(), 9).resId);
    }

    @Test
    public void waitingCountsChillyAndCold() {
        WelcomeMessages.Message m = WelcomeMessages.pick(
                counts(Contact.create("A", 1, NOW - 5 * DAY), Contact.create("B", 10, NOW - 7 * DAY)), 15);
        assertEquals(R.string.welcome_waiting, m.resId);
        assertEquals(2, m.count);
    }

    @Test
    public void chillyAloneIsWaitingToo() {
        WelcomeMessages.Message m =
                WelcomeMessages.pick(counts(Contact.create("B", 10, NOW - 7 * DAY)), 15);
        assertEquals(R.string.welcome_waiting, m.resId);
        assertEquals(1, m.count);
    }

    @Test
    public void allGoodDependsOnHour() {
        StatusCounts hot = counts(Contact.create("A", 10, NOW));
        assertEquals(R.string.welcome_all_good_morning, WelcomeMessages.pick(hot, 8).resId);
        assertEquals(R.string.welcome_all_good, WelcomeMessages.pick(hot, 20).resId);
    }
}
