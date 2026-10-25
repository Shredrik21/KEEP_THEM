package com.example.keepthem.frontend.activity_contacts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.frontend.activity_main.StatusCounts;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ContactsViewModelTest {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final long NOW = 100L * DAY_MS;

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private final List<List<ContactListItem>> emitted = new ArrayList<>();
    private MutableLiveData<List<Contact>> contacts;

    @Before
    public void setUp() {
        contacts = new MutableLiveData<>();
        ContactsViewModel viewModel = new ContactsViewModel(contacts, () -> NOW);
        viewModel.getContacts().observeForever(emitted::add);
    }

    @Test
    public void contacts_mapsEachContactToItemWithStatusAtFixedNow() {
        Contact hot = Contact.create("Anna", 10, NOW);
        Contact cold = Contact.create("Boris", 10, NOW - 11 * DAY_MS);

        contacts.setValue(List.of(hot, cold));

        List<ContactListItem> items = last();
        assertEquals(2, items.size());
        assertEquals(hot.getId(), items.get(1).getId());
        assertEquals("Anna", items.get(1).getName());
        assertEquals(ConnectionStatus.HOT, items.get(1).getStatus());
        assertEquals(cold.getId(), items.get(0).getId());
        assertEquals(ConnectionStatus.COLD, items.get(0).getStatus());
    }

    @Test
    public void contacts_treatsNullListAsEmpty() {
        contacts.setValue(null);

        assertTrue(last().isEmpty());
    }

    @Test
    public void contacts_putsMostUrgentFirstThenByName() {
        Contact relaxed = Contact.create("Vera", 30, NOW);
        Contact overdue = Contact.create("Gleb", 5, NOW - 9 * DAY_MS);
        Contact soonB = Contact.create("boris", 10, NOW - 7 * DAY_MS);
        Contact soonA = Contact.create("Anna", 10, NOW - 7 * DAY_MS);

        contacts.setValue(List.of(relaxed, overdue, soonB, soonA));

        List<ContactListItem> items = last();
        assertEquals("Gleb", items.get(0).getName());
        assertEquals(0, items.get(0).getDaysLeft());
        assertEquals("Anna", items.get(1).getName());
        assertEquals(3, items.get(1).getDaysLeft());
        assertEquals("boris", items.get(2).getName());
        assertEquals("Vera", items.get(3).getName());
        assertEquals(30, items.get(3).getDaysLeft());
    }

    @Test
    public void statusCounts_countsContactsPerStatus() {
        ContactsViewModel viewModel = new ContactsViewModel(contacts, () -> NOW);
        List<StatusCounts> counts = new ArrayList<>();
        viewModel.getStatusCounts().observeForever(counts::add);

        contacts.setValue(
                List.of(
                        Contact.create("Anna", 10, NOW),
                        Contact.create("Boris", 10, NOW),
                        Contact.create("Gleb", 10, NOW - 11 * DAY_MS)));

        StatusCounts result = counts.get(counts.size() - 1);
        assertEquals(2, result.get(ConnectionStatus.HOT));
        assertEquals(0, result.get(ConnectionStatus.WARM));
        assertEquals(1, result.get(ConnectionStatus.COLD));
    }

    @Test
    public void contactListItem_equalityFollowsDisplayedFields() {
        UUID id = UUID.randomUUID();
        ContactListItem item = new ContactListItem(id, "Anna", ConnectionStatus.HOT, 9);
        ContactListItem same = new ContactListItem(id, "Anna", ConnectionStatus.HOT, 9);

        assertEquals(item, same);
        assertEquals(item.hashCode(), same.hashCode());
        assertNotEquals(item, new ContactListItem(id, "Anna", ConnectionStatus.WARM, 9));
        assertNotEquals(item, new ContactListItem(id, "Anya", ConnectionStatus.HOT, 9));
        assertNotEquals(item, new ContactListItem(id, "Anna", ConnectionStatus.HOT, 8));
    }

    @Test
    public void contacts_carryLimitDaysSinceAndNewestChannel() {
        MutableLiveData<List<Interaction>> interactions = new MutableLiveData<>();
        ContactsViewModel viewModel = new ContactsViewModel(contacts, interactions, () -> NOW);
        List<List<ContactListItem>> rows = new ArrayList<>();
        viewModel.getContacts().observeForever(rows::add);
        Contact anna = Contact.create("Anna", 10, NOW - 4 * DAY_MS);

        contacts.setValue(List.of(anna));
        interactions.setValue(
                List.of(
                        Interaction.create(anna.getId(), NOW - 9 * DAY_MS, ChannelType.CALL, null),
                        Interaction.create(anna.getId(), NOW - 4 * DAY_MS, ChannelType.VK, null)));

        ContactListItem item = rows.get(rows.size() - 1).get(0);
        assertEquals(10, item.getThresholdDays());
        assertEquals(4, item.getDaysSince());
        assertEquals(ChannelType.VK, item.getLastChannel());
    }

    @Test
    public void newestChannels_skipsContactWhoseNewestInteractionHasNoChannel() {
        UUID id = UUID.randomUUID();

        Map<UUID, ChannelType> channels =
                ContactsViewModel.newestChannels(
                        List.of(
                                Interaction.create(id, 1, ChannelType.CALL, null),
                                Interaction.create(id, 2, null, "coffee")));

        assertTrue(channels.isEmpty());
    }

    private List<ContactListItem> last() {
        return emitted.get(emitted.size() - 1);
    }

    @Test
    public void contacts_sortsBySilenceRelativeToLimitBeyondTheLimit() {
        Contact longOverdue = Contact.create("Yan", 7, NOW - 20 * DAY_MS);
        Contact justOverdue = Contact.create("Ann", 7, NOW - 9 * DAY_MS);
        Contact slowRhythm = Contact.create("Bob", 30, NOW - 25 * DAY_MS);

        contacts.setValue(List.of(justOverdue, slowRhythm, longOverdue));

        List<ContactListItem> items = last();
        assertEquals("Yan", items.get(0).getName());
        assertEquals("Ann", items.get(1).getName());
        assertEquals("Bob", items.get(2).getName());
    }

    @Test
    public void contacts_marksTalkedTodayAndKeepsLastInteraction() {
        Contact today = Contact.create("Anna", 7, NOW);
        Contact earlier = Contact.create("Boris", 7, NOW - 3 * DAY_MS);

        contacts.setValue(List.of(today, earlier));

        List<ContactListItem> items = last();
        ContactListItem boris = items.get(0);
        ContactListItem anna = items.get(1);
        assertTrue(anna.isTalkedToday());
        assertEquals(NOW, anna.getLastInteraction());
        assertEquals(false, boris.isTalkedToday());
        assertEquals(NOW - 3 * DAY_MS, boris.getLastInteraction());
    }

    @Test
    public void quickChannel_prefersLastUsedTypeAndSkipsMeetings() {
        UUID id = UUID.randomUUID();
        ContactChannel meet = ContactChannel.create(id, ChannelType.MEET, "кофе");
        ContactChannel call = ContactChannel.create(id, ChannelType.CALL, "+7900");
        ContactChannel vk = ContactChannel.create(id, ChannelType.VK, "durov");

        assertEquals(vk, ContactsViewModel.quickChannel(List.of(meet, call, vk), ChannelType.VK));
        assertEquals(call, ContactsViewModel.quickChannel(List.of(meet, call, vk), null));
        assertEquals(null, ContactsViewModel.quickChannel(List.of(meet), ChannelType.MEET));
        assertEquals(null, ContactsViewModel.quickChannel(null, ChannelType.VK));
    }

    @Test
    public void contacts_carrySilenceBeyondTheLimit() {
        contacts.setValue(List.of(Contact.create("Anna", 10, NOW - 15 * DAY_MS)));

        assertEquals(1.5, last().get(0).getSilence(), 1e-9);
    }
}
