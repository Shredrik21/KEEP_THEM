package com.example.keepthem.usecase.home;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DailyQuotaUseCaseTest {
    private static final long DAY = DailyQuotaUseCase.DAY_MS;
    private static final long HOUR = DAY / 24;
    private static final long START = 100L * DAY;
    private static final long NOW = START + 10 * HOUR;

    private MemoryStore store;
    private DailyQuotaUseCase useCase;

    @Before
    public void setUp() {
        store = new MemoryStore();
        useCase = new DailyQuotaUseCase(store);
    }

    @Test
    public void nobodyOutOfTouch_quotaIsEmptyAndNotKept() {
        List<Contact> contacts = List.of(contact("Hot", 10, NOW - DAY));

        List<UUID> quota = useCase.quotaFor(contacts, List.of(), NOW, START);

        assertTrue(quota.isEmpty());
        assertNull(store.saved);
    }

    @Test
    public void twoOutOfTouch_quotaHoldsBoth() {
        Contact cold = contact("Cold", 7, NOW - 20 * DAY);
        Contact justDue = contact("Just due", 7, NOW - 7 * DAY);
        Contact hot = contact("Hot", 10, NOW - DAY);

        List<UUID> quota = useCase.quotaFor(List.of(justDue, hot, cold), List.of(), NOW, START);

        assertEquals(List.of(cold.getId(), justDue.getId()), quota);
    }

    @Test
    public void limitNotOverYet_staysOutOfTheQuota_evenWhenTheRingIsAlmostOpen() {
        Contact chilly = contact("Chilly", 10, NOW - 7 * DAY);

        List<UUID> quota = useCase.quotaFor(List.of(chilly), List.of(), NOW, START);

        assertTrue(quota.isEmpty());
    }

    @Test
    public void limitRunningOutToday_isInTodaysQuota() {
        // Tim, every 3 days: last talk 3 days ago at 15:00, so his limit runs out today at 15:00.
        Contact tim = contact("Tim", 3, START - 3 * DAY + 15 * HOUR);

        List<UUID> quota = useCase.quotaFor(List.of(tim), List.of(), START + HOUR, START);

        assertEquals(List.of(tim.getId()), quota);
    }

    @Test
    public void limitRunningOutTomorrow_isNotInTodaysQuota() {
        Contact tim = contact("Tim", 3, START - 2 * DAY + 15 * HOUR);

        List<UUID> quota = useCase.quotaFor(List.of(tim), List.of(), NOW, START);

        assertTrue(quota.isEmpty());
    }

    @Test
    public void threeOutOfTouch_quotaHoldsAllThree() {
        List<Contact> contacts = coldContacts(3);

        List<UUID> quota = useCase.quotaFor(contacts, List.of(), NOW, START);

        assertEquals(3, quota.size());
    }

    @Test
    public void tenOutOfTouch_quotaHoldsTheThreeMostUrgent() {
        List<Contact> contacts = coldContacts(10);

        List<UUID> quota = useCase.quotaFor(contacts, List.of(), NOW, START);

        // coldContacts(n): the i-th is silent 8 + i days, so the last three are the most urgent
        assertEquals(
                List.of(contacts.get(9).getId(), contacts.get(8).getId(), contacts.get(7).getId()),
                quota);
        assertEquals(new DailyQuotaUseCase.Saved(START, quota), store.saved);
    }

    @Test
    public void priority_isSilenceRelativeToTheLimit_thenName() {
        Contact longLimit = contact("Long limit", 30, NOW - 40 * DAY); // 1.33 of the limit
        Contact shortLimit = contact("Short limit", 7, NOW - 14 * DAY); // 2.0 of the limit
        Contact bob = contact("Bob", 7, NOW - 10 * DAY);
        Contact anna = contact("anna", 7, NOW - 10 * DAY);

        List<UUID> quota =
                useCase.quotaFor(List.of(longLimit, bob, shortLimit, anna), List.of(), NOW, START);

        assertEquals(List.of(shortLimit.getId(), anna.getId(), bob.getId()), quota);
    }

    @Test
    public void talkToday_doesNotBringInSomeoneNew() {
        List<Contact> contacts = coldContacts(5);
        List<UUID> morning = useCase.quotaFor(contacts, List.of(), NOW, START);
        UUID talkedTo = morning.get(0);
        List<Contact> after = new ArrayList<>(contacts);
        after.replaceAll(c -> c.getId().equals(talkedTo) ? withLastTalk(c, NOW) : c);

        List<UUID> quota =
                useCase.quotaFor(
                        after, List.of(Interaction.create(talkedTo, NOW, null, null)), NOW, START);

        assertEquals(morning, quota);
    }

    @Test
    public void talkBeforeThePick_stillCountsThePersonAsOutOfTouchThisMorning() {
        UUID id = UUID.randomUUID();
        Contact talkedEarly = new Contact(id, "Early", 7, START + HOUR);
        List<Interaction> history =
                List.of(
                        Interaction.create(id, START - 20 * DAY, null, null),
                        Interaction.create(id, START + HOUR, null, null));

        List<UUID> quota = useCase.quotaFor(List.of(talkedEarly), history, NOW, START);

        assertEquals(List.of(id), quota);
    }

    @Test
    public void newDay_picksANewQuota() {
        Contact first = contact("First", 7, NOW - 20 * DAY);
        useCase.quotaFor(List.of(first), List.of(), NOW, START);
        Contact second = contact("Second", 7, NOW - 30 * DAY);
        List<Contact> tomorrow = List.of(withLastTalk(first, NOW), second);

        List<UUID> quota = useCase.quotaFor(tomorrow, List.of(), NOW + DAY, START + DAY);

        assertEquals(List.of(second.getId()), quota);
        assertEquals(START + DAY, store.saved.day());
    }

    @Test
    public void deletedContact_dropsOutWithoutReplacement() {
        List<Contact> contacts = coldContacts(4);
        List<UUID> morning = useCase.quotaFor(contacts, List.of(), NOW, START);
        List<Contact> left = new ArrayList<>(contacts);
        left.removeIf(c -> c.getId().equals(morning.get(1)));

        List<UUID> quota = useCase.quotaFor(left, List.of(), NOW, START);

        assertEquals(List.of(morning.get(0), morning.get(2)), quota);
    }

    @Test
    public void emptyQuota_isPickedAgainWhenSomeoneCoolsDownTheSameDay() {
        Contact lena = contact("Lena", 10, NOW - DAY);
        assertTrue(useCase.quotaFor(List.of(lena), List.of(), NOW, START).isEmpty());

        List<UUID> quota = useCase.quotaFor(List.of(lena), List.of(), NOW + 9 * DAY, START);

        assertEquals(List.of(lena.getId()), quota);
    }

    @Test
    public void historyNotLoadedYet_quotaIsShownButNotKept() {
        List<Contact> contacts = coldContacts(2);

        List<UUID> quota = useCase.quotaFor(contacts, null, NOW, START);

        assertEquals(2, quota.size());
        assertNull(store.saved);
    }

    /** n COLD contacts with limit 7; the i-th is silent 8 + i days. */
    private static List<Contact> coldContacts(int n) {
        List<Contact> contacts = new ArrayList<>();
        for (int i = 0; i < n; i++) contacts.add(contact("C" + i, 7, NOW - (8 + i) * DAY));
        return contacts;
    }

    private static Contact contact(String name, int limit, long lastTalk) {
        return Contact.create(name, limit, lastTalk);
    }

    private static Contact withLastTalk(Contact contact, long time) {
        return new Contact(contact.getId(), contact.getName(), contact.getThresholdDays(), time);
    }

    private static final class MemoryStore implements DailyQuotaUseCase.Store {
        DailyQuotaUseCase.Saved saved;

        @Override
        public DailyQuotaUseCase.Saved load() {
            return saved;
        }

        @Override
        public void save(DailyQuotaUseCase.Saved saved) {
            this.saved = saved;
        }
    }
}
