package com.example.keepthem.frontend.activity_statistics;

import static org.junit.Assert.assertEquals;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class StatisticsTest {
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final long NOW = 1000 * DAY;

    @Test
    public void countsByStatusAndPeriod() {
        List<Contact> contacts = List.of(
                Contact.create("Hot", 10, NOW),
                Contact.create("Week", 30, NOW - 6 * DAY),
                Contact.create("Month", 60, NOW - 20 * DAY),
                Contact.create("Cold", 5, NOW - 40 * DAY));

        Statistics stats = Statistics.of(contacts, NOW);

        assertEquals(4, stats.total);
        assertEquals(2, stats.contactedLastWeek);
        assertEquals(3, stats.contactedLastMonth);
        assertEquals(1, stats.byStatus.get(ConnectionStatus.COLD));
    }

    @Test
    public void missingLongestSortedByOverdueDaysAndLimited() {
        List<Contact> contacts = new ArrayList<>();
        for (int i = 1; i <= 7; i++) contacts.add(Contact.create("C" + i, 1, NOW - (1 + i) * DAY));

        Statistics stats = Statistics.of(contacts, NOW);

        assertEquals(Statistics.MISSING_LIMIT, stats.missingLongest.size());
        assertEquals("C7", stats.missingLongest.get(0).name);
        assertEquals(7, stats.missingLongest.get(0).days);
    }

    @Test
    public void emptyList() {
        Statistics stats = Statistics.of(null, NOW);
        assertEquals(0, stats.total);
        assertEquals(0, stats.missingLongest.size());
    }
}
