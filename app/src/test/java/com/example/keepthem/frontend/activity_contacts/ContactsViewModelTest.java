package com.example.keepthem.frontend.activity_contacts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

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
        assertEquals(hot.getId(), items.get(0).getId());
        assertEquals("Anna", items.get(0).getName());
        assertEquals(ConnectionStatus.HOT, items.get(0).getStatus());
        assertEquals(cold.getId(), items.get(1).getId());
        assertEquals(ConnectionStatus.COLD, items.get(1).getStatus());
    }

    @Test
    public void contacts_treatsNullListAsEmpty() {
        contacts.setValue(null);

        assertTrue(last().isEmpty());
    }

    @Test
    public void contactListItem_equalityFollowsDisplayedFields() {
        UUID id = UUID.randomUUID();
        ContactListItem item = new ContactListItem(id, "Anna", ConnectionStatus.HOT);
        ContactListItem same = new ContactListItem(id, "Anna", ConnectionStatus.HOT);

        assertEquals(item, same);
        assertEquals(item.hashCode(), same.hashCode());
        assertNotEquals(item, new ContactListItem(id, "Anna", ConnectionStatus.WARM));
        assertNotEquals(item, new ContactListItem(id, "Anya", ConnectionStatus.HOT));
    }

    private List<ContactListItem> last() {
        return emitted.get(emitted.size() - 1);
    }
}
