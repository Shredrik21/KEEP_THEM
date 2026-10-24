package com.example.keepthem.frontend.contact_detail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.List;

import org.junit.Rule;
import org.junit.Test;

public class ContactDetailViewModelTest {
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final long NOW = 100 * DAY;

    @Rule public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    private final MutableLiveData<List<Contact>> contacts = new MutableLiveData<>();

    private ContactDetailViewModel viewModelFor(Contact contact) {
        return new ContactDetailViewModel(contact.getId(), contacts,
                new MutableLiveData<>(), new MutableLiveData<>(), new MutableLiveData<>(), () -> NOW);
    }

    @Test
    public void header_showsContactStatusAndDaysLeft() {
        Contact anna = Contact.create("Anna", 10, NOW - 3 * DAY);
        Contact bob = Contact.create("Bob", 10, NOW);
        ContactDetailViewModel viewModel = viewModelFor(anna);
        viewModel.getHeader().observeForever(h -> { });

        contacts.setValue(List.of(bob, anna));

        ContactDetailViewModel.Header header = viewModel.getHeader().getValue();
        assertEquals(anna.getId(), header.contact.getId());
        assertEquals(ConnectionStatus.WARM, header.status);
        assertEquals(7, header.daysLeft);
    }

    @Test
    public void header_isNullWhenContactDeleted() {
        Contact anna = Contact.create("Anna", 10, NOW);
        ContactDetailViewModel viewModel = viewModelFor(anna);
        viewModel.getHeader().observeForever(h -> { });

        contacts.setValue(List.of());

        assertNull(viewModel.getHeader().getValue());
    }

    @Test
    public void toHeader_coldContactHasZeroDaysLeft() {
        Contact anna = Contact.create("Anna", 1, NOW - 5 * DAY);
        ContactDetailViewModel.Header header = ContactDetailViewModel.toHeader(anna, NOW);
        assertEquals(ConnectionStatus.COLD, header.status);
        assertEquals(0, header.daysLeft);
    }
}
