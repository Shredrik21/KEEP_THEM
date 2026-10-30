package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HomeStateTest {
    private static final long DAY = HomeState.DAY_MS;
    private static final long HOUR = DAY / 24;
    private static final long START = 100L * DAY;
    private static final long NOW = START + 18 * HOUR;

    @Test
    public void noContacts_isEmptyAndNotAllGood() {
        HomeState state = HomeState.of(List.of(), List.of(), List.of(), NOW, START);

        assertFalse(state.hasContacts());
        assertFalse(state.isAllGood());
        assertEquals(0, state.goal());
    }

    @Test
    public void open_holdsOnlyContactsWhoseLimitRanOut_longestSilenceRelativeToLimitFirst() {
        Contact hot = contact("Hot", 10, NOW - DAY);
        Contact chilly = contact("Chilly", 10, NOW - 7 * DAY);
        Contact coldLong = contact("Cold long", 7, NOW - 20 * DAY);
        Contact coldShort = contact("Cold short", 7, NOW - 9 * DAY);
        Contact justDue = contact("Just due", 7, NOW - 7 * DAY);

        HomeState state =
                HomeState.of(
                        List.of(hot, chilly, justDue, coldShort, coldLong),
                        List.of(),
                        List.of(),
                        NOW,
                        START);

        assertEquals(3, state.open().size());
        assertEquals("Cold long", state.open().get(0).name());
        assertEquals("Cold short", state.open().get(1).name());
        assertEquals("Just due", state.open().get(2).name());
        assertEquals(20, state.open().get(0).daysSilent());
        assertFalse(state.isAllGood());
    }

    @Test
    public void today_countsTalksWithContactsThatWereOpenThisMorning() {
        UUID id = UUID.randomUUID();
        long before = START - 12 * DAY;
        Contact talked = new Contact(id, "Kostya", 7, NOW - HOUR);
        Contact stillOpen = contact("Anya", 7, NOW - 16 * DAY);
        List<Interaction> history =
                List.of(talk(id, before, null), talk(id, NOW - HOUR, ChannelType.CALL));

        HomeState state = HomeState.of(List.of(talked, stillOpen), history, List.of(), NOW, START);

        assertEquals(1, state.today().size());
        assertEquals("Kostya", state.today().get(0).name());
        assertEquals(1, state.done());
        assertEquals(2, state.goal());
        assertEquals(ConnectionStatus.HOT, state.today().get(0).status());
    }

    @Test
    public void today_skipsContactsThatWereClosedThisMorning_butTalkedTodayKeepsThem() {
        UUID id = UUID.randomUUID();
        Contact warm = new Contact(id, "Lena", 10, NOW - HOUR);
        List<Interaction> history =
                List.of(talk(id, START - 2 * DAY, null), talk(id, NOW - HOUR, ChannelType.VK));

        HomeState state = HomeState.of(List.of(warm), history, List.of(), NOW, START);

        assertTrue(state.today().isEmpty());
        assertEquals(0, state.goal());
        assertTrue(state.isAllGood());
        assertEquals(1, state.talkedToday().size());
        assertEquals(ChannelType.VK, state.talkedToday().get(0).lastChannelToday());
        assertEquals(1, state.talksToday());
    }

    @Test
    public void contactWithNoTalkBeforeToday_isNotInTheGoal() {
        UUID id = UUID.randomUUID();
        Contact added = new Contact(id, "New", 7, NOW - HOUR);

        HomeState state =
                HomeState.of(
                        List.of(added), List.of(talk(id, NOW - HOUR, null)), List.of(), NOW, START);

        assertTrue(state.today().isEmpty());
        assertEquals(1, state.talkedToday().size());
        assertNull(state.talkedToday().get(0).lastChannelToday());
    }

    @Test
    public void talkedToday_newestTalkFirst_andTalksTodayCountsEveryTalk() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        List<Contact> contacts =
                List.of(
                        new Contact(first, "Morning", 7, START + 9 * HOUR),
                        new Contact(second, "Evening", 7, START + 17 * HOUR));
        List<Interaction> history = new ArrayList<>();
        history.add(talk(first, START + 8 * HOUR, ChannelType.CALL));
        history.add(talk(first, START + 9 * HOUR, ChannelType.TELEGRAM));
        history.add(talk(second, START + 17 * HOUR, ChannelType.MEET));
        history.add(talk(second, START - 3 * DAY, null));

        HomeState state = HomeState.of(contacts, history, List.of(), NOW, START);

        assertEquals("Evening", state.talkedToday().get(0).name());
        assertEquals("Morning", state.talkedToday().get(1).name());
        assertEquals(ChannelType.TELEGRAM, state.talkedToday().get(1).lastChannelToday());
        assertEquals(3, state.talksToday());
    }

    @Test
    public void items_carryTheirSavedChannels() {
        Contact cold = contact("Cold", 7, NOW - 20 * DAY);
        ContactChannel call = ContactChannel.create(cold.getId(), ChannelType.CALL, "+7000");
        ContactChannel other =
                ContactChannel.create(UUID.randomUUID(), ChannelType.TELEGRAM, "@other");

        HomeState state = HomeState.of(List.of(cold), List.of(), List.of(call, other), NOW, START);

        assertEquals(List.of(call), state.open().get(0).channels());
    }

    @Test
    public void futureTalks_areIgnored() {
        UUID id = UUID.randomUUID();
        Contact cold = new Contact(id, "Cold", 7, NOW - 20 * DAY);

        HomeState state =
                HomeState.of(
                        List.of(cold), List.of(talk(id, NOW + HOUR, null)), List.of(), NOW, START);

        assertEquals(0, state.talksToday());
        assertTrue(state.talkedToday().isEmpty());
    }

    @Test
    public void quota_limitsOpenToItsPeople_inItsOrder_andSkipsDeletedOnes() {
        Contact a = contact("A", 7, NOW - 20 * DAY);
        Contact b = contact("B", 7, NOW - 30 * DAY);
        Contact notInQuota = contact("Not in quota", 7, NOW - 40 * DAY);
        List<UUID> quota = List.of(a.getId(), UUID.randomUUID(), b.getId());

        HomeState state =
                HomeState.of(List.of(a, b, notInQuota), List.of(), List.of(), quota, NOW, START);

        assertEquals(2, state.open().size());
        assertEquals("A", state.open().get(0).name());
        assertEquals("B", state.open().get(1).name());
        assertEquals(2, state.goal());
        assertFalse(state.isQuotaClosed());
    }

    @Test
    public void quota_isClosedWhenEveryoneOfItWasTalkedToToday() {
        UUID id = UUID.randomUUID();
        Contact talked = new Contact(id, "Kostya", 7, NOW - HOUR);
        Contact other = contact("Other", 7, NOW - 20 * DAY);

        HomeState state =
                HomeState.of(
                        List.of(talked, other),
                        List.of(talk(id, NOW - HOUR, null)),
                        List.of(),
                        List.of(id),
                        NOW,
                        START);

        assertTrue(state.isAllGood());
        assertTrue(state.isQuotaClosed());
        assertTrue(state.othersOpen());
        assertEquals(1, state.done());
        assertEquals(1, state.goal());
    }

    @Test
    public void emptyQuota_isAllGoodButNotClosed() {
        Contact hot = contact("Hot", 10, NOW - DAY);

        HomeState state = HomeState.of(List.of(hot), List.of(), List.of(), List.of(), NOW, START);

        assertTrue(state.isAllGood());
        assertFalse(state.isQuotaClosed());
        assertFalse(state.othersOpen());
        assertEquals(0, state.goal());
    }

    @Test
    public void loading_isNotTheFirstRun_untilRoomAnswersWithNoContacts() {
        HomeState loading = HomeState.loading();
        HomeState beforeRoom = HomeState.of(null, null, null, NOW, START);
        HomeState noContacts = HomeState.of(List.of(), List.of(), List.of(), NOW, START);

        assertFalse(loading.loaded());
        assertFalse(loading.isFirstRun());
        assertFalse(beforeRoom.loaded());
        assertTrue(noContacts.loaded());
        assertTrue(noContacts.isFirstRun());
    }

    private static Contact contact(String name, int limit, long lastTalk) {
        return Contact.create(name, limit, lastTalk);
    }

    private static Interaction talk(UUID contactId, long time, ChannelType channel) {
        return Interaction.create(contactId, time, channel, null);
    }
}
