package com.example.keepthem.frontend.activity_statistics;

import static org.junit.Assert.assertEquals;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StatisticsTest {
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final long NOW = 1000 * DAY;
    private static final UUID ID = UUID.randomUUID();

    @Test
    public void countsByStatusAndInTouchPercent() {
        List<Contact> contacts =
                List.of(
                        Contact.create("Hot", 10, NOW),
                        Contact.create("Week", 30, NOW - 6 * DAY),
                        Contact.create("Month", 60, NOW - 20 * DAY),
                        Contact.create("Cold", 5, NOW - 40 * DAY));

        Statistics stats = Statistics.of(contacts, List.of(), NOW);

        assertEquals(4, stats.total);
        assertEquals(1, stats.byStatus.get(ConnectionStatus.COLD));
        assertEquals(75, stats.inTouchPercent);
    }

    @Test
    public void countsInteractionsByPeriodWeekAndChannel() {
        List<Interaction> interactions =
                List.of(
                        Interaction.create(ID, NOW - DAY, ChannelType.CALL, null),
                        Interaction.create(ID, NOW - 2 * DAY, ChannelType.CALL, null),
                        Interaction.create(ID, NOW - 10 * DAY, ChannelType.TELEGRAM, null),
                        Interaction.create(ID, NOW - 20 * DAY, null, null),
                        Interaction.create(ID, NOW - 50 * DAY, ChannelType.VK, null));

        Statistics stats = Statistics.of(List.of(), interactions, NOW);

        assertEquals(2, stats.interactionsLastWeek);
        assertEquals(4, stats.interactionsLastMonth);
        assertEquals(2, (int) stats.byChannelLastMonth.get(ChannelType.CALL));
        assertEquals(1, stats.noChannelLastMonth);
        assertEquals(Statistics.WEEKS, stats.weekly.size());
        assertEquals(2, (int) stats.weekly.get(Statistics.WEEKS - 1));
        assertEquals(1, (int) stats.weekly.get(Statistics.WEEKS - 2));
        assertEquals(1, (int) stats.weekly.get(0));
    }

    @Test
    public void coolingSoonSortedByDaysLeft() {
        List<Contact> contacts =
                List.of(
                        Contact.create("Three", 10, NOW - 7 * DAY),
                        Contact.create("One", 10, NOW - 9 * DAY),
                        Contact.create("Far", 10, NOW - DAY));

        Statistics stats = Statistics.of(contacts, null, NOW);

        assertEquals(2, stats.coolingSoon.size());
        assertEquals("One", stats.coolingSoon.get(0).name);
        assertEquals(1, stats.coolingSoon.get(0).days);
    }

    @Test
    public void missingLongestSortedByOverdueDaysAndLimited() {
        List<Contact> contacts = new ArrayList<>();
        for (int i = 1; i <= 7; i++) contacts.add(Contact.create("C" + i, 1, NOW - (1 + i) * DAY));

        Statistics stats = Statistics.of(contacts, null, NOW);

        assertEquals(Statistics.LIST_LIMIT, stats.missingLongest.size());
        assertEquals("C7", stats.missingLongest.get(0).name);
        assertEquals(7, stats.missingLongest.get(0).days);
    }

    @Test
    public void emptyLists() {
        Statistics stats = Statistics.of(null, null, NOW);
        assertEquals(0, stats.total);
        assertEquals(0, stats.inTouchPercent);
        assertEquals(0, stats.missingLongest.size());
    }
}
