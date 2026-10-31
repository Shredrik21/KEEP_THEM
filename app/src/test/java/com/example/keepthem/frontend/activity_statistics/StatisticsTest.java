package com.example.keepthem.frontend.activity_statistics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
    private static final UUID OTHER = UUID.randomUUID();

    @Test
    public void inTouchCountsOnlyClosedRings() {
        List<Contact> contacts =
                List.of(
                        Contact.create("Hot", 10, NOW),
                        Contact.create("Week", 30, NOW - 6 * DAY),
                        Contact.create("Month", 60, NOW - 20 * DAY),
                        Contact.create("Chilly", 10, NOW - 7 * DAY),
                        Contact.create("Cold", 5, NOW - 40 * DAY));

        Statistics stats = Statistics.of(contacts, List.of(), NOW);

        assertEquals(5, stats.total);
        assertEquals(1, stats.byStatus.get(ConnectionStatus.CHILLY));
        assertEquals(1, stats.byStatus.get(ConnectionStatus.COLD));
        // HOT + WARM only: CHILLY is "пора пообщаться", not "на связи".
        assertEquals(3, stats.inTouch);
        assertEquals(60, stats.inTouchPercent);
    }

    @Test
    public void talkJustLogged_isHot() {
        Contact talked = Contact.create("Talked", 5, NOW);

        Statistics stats = Statistics.of(List.of(talked), List.of(), NOW);

        assertEquals(1, stats.byStatus.get(ConnectionStatus.HOT));
        assertEquals(1, stats.inTouch);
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
    public void niceToTalk_isChillyOnly_closestToTheLimitFirst_withDaysSinceTheTalk() {
        List<Contact> contacts =
                List.of(
                        Contact.create("JustTalked", 10, NOW),
                        Contact.create("Warm", 10, NOW - 4 * DAY),
                        Contact.create("Chilly7", 10, NOW - 7 * DAY),
                        Contact.create("Chilly9", 10, NOW - 9 * DAY),
                        Contact.create("Overdue", 10, NOW - 12 * DAY));

        Statistics stats = Statistics.of(contacts, null, NOW);

        assertEquals(2, stats.niceToTalk.size());
        assertEquals("Chilly9", stats.niceToTalk.get(0).name);
        assertEquals(9, stats.niceToTalk.get(0).days);
        assertEquals("Chilly7", stats.niceToTalk.get(1).name);
        assertEquals(7, stats.niceToTalk.get(1).days);
    }

    @Test
    public void percentagesAlwaysAddUpTo100() {
        int[] thirds = Statistics.percentages(new int[] {1, 1, 1});
        assertEquals(100, thirds[0] + thirds[1] + thirds[2]);
        int[] split = Statistics.percentages(new int[] {2, 1});
        assertEquals(67, split[0]);
        assertEquals(33, split[1]);
        assertEquals(0, Statistics.percentages(new int[] {0, 0})[0]);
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
        assertEquals(0, stats.niceToTalk.size());
        assertFalse(stats.hasTalks);
    }

    @Test
    public void hasTalks_falseWhenOnlyMarkedCreationEntries() {
        List<Interaction> interactions =
                List.of(Interaction.start(ID, NOW - DAY), Interaction.start(OTHER, NOW));

        Statistics stats = Statistics.of(List.of(), interactions, NOW);

        assertFalse(stats.hasTalks);
        assertEquals(0, stats.noChannelLastMonth);
    }

    @Test
    public void hasTalks_trueForTalkWithoutChannel_creationEntryNotCounted() {
        List<Interaction> interactions =
                List.of(
                        Interaction.start(ID, NOW - 10 * DAY),
                        Interaction.create(ID, NOW - DAY, null, null));

        Statistics stats = Statistics.of(List.of(), interactions, NOW);

        assertTrue(stats.hasTalks);
        assertTrue(stats.byChannelLastMonth.isEmpty());
        assertEquals(1, stats.noChannelLastMonth);
    }

    @Test
    public void unmarkedEntriesBeforeTheMark_earliestOfAContactIsItsCreation() {
        long marksSince = NOW - 5 * DAY;
        List<Interaction> interactions =
                List.of(
                        // Written before the mark existed: creation entries of two contacts.
                        Interaction.create(ID, NOW - 40 * DAY, null, null),
                        Interaction.create(OTHER, NOW - 20 * DAY, null, null));

        Statistics stats = Statistics.of(List.of(), interactions, NOW, marksSince);

        assertFalse(stats.hasTalks);
        assertEquals(0, stats.noChannelLastMonth);
    }

    @Test
    public void unmarkedEntriesBeforeTheMark_laterOnesAreTalks() {
        long marksSince = NOW - 5 * DAY;
        List<Interaction> interactions =
                List.of(
                        Interaction.create(ID, NOW - 40 * DAY, null, null),
                        Interaction.create(ID, NOW - 10 * DAY, null, null),
                        // After the mark: a talk even as the contact's first entry.
                        Interaction.create(OTHER, NOW - DAY, null, null));

        Statistics stats = Statistics.of(List.of(), interactions, NOW, marksSince);

        assertTrue(stats.hasTalks);
        assertEquals(2, stats.noChannelLastMonth);
    }

    @Test
    public void hasTalks_trueForOldTalk_whileTheMonthIsEmpty() {
        List<Interaction> interactions =
                List.of(
                        Interaction.start(ID, NOW - 300 * DAY),
                        Interaction.create(ID, NOW - 200 * DAY, ChannelType.TELEGRAM, null));

        Statistics stats = Statistics.of(List.of(), interactions, NOW);

        // The card stays visible and says "За месяц разговоров не было".
        assertTrue(stats.hasTalks);
        assertTrue(stats.byChannelLastMonth.isEmpty());
        assertEquals(0, stats.noChannelLastMonth);
    }

    @Test
    public void hasTalks_trueForTalkWithChannelThisMonth() {
        Statistics stats =
                Statistics.of(
                        List.of(),
                        List.of(Interaction.create(ID, NOW - DAY, ChannelType.CALL, null)),
                        NOW);

        assertTrue(stats.hasTalks);
        assertEquals(1, (int) stats.byChannelLastMonth.get(ChannelType.CALL));
    }
}
