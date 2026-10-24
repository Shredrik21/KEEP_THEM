package com.example.keepthem.frontend.activity_contacts;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.frontend.activity_main.StatusCounts;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.LongSupplier;

/**
 * Contacts screen state: list rows with the status computed once per update, most urgent first
 * (fewest days left, then by name), and the number of contacts per status for the counters.
 */
public class ContactsViewModel extends ViewModel {
    private static final Comparator<ContactListItem> MOST_URGENT_FIRST =
            Comparator.comparingLong(ContactListItem::getDaysLeft)
                    .thenComparing(ContactListItem::getName, String.CASE_INSENSITIVE_ORDER);

    private final LiveData<List<ContactListItem>> contacts;
    private final LiveData<StatusCounts> statusCounts;

    public ContactsViewModel(LiveData<List<Contact>> contacts, LongSupplier clock) {
        this.contacts = Transformations.map(contacts, list -> toItems(list, clock.getAsLong()));
        this.statusCounts =
                Transformations.map(contacts, list -> StatusCounts.of(list, clock.getAsLong()));
    }

    public LiveData<List<ContactListItem>> getContacts() {
        return contacts;
    }

    public LiveData<StatusCounts> getStatusCounts() {
        return statusCounts;
    }

    private static List<ContactListItem> toItems(List<Contact> contacts, long now) {
        List<ContactListItem> items = new ArrayList<>();
        if (contacts == null) return items;
        for (Contact contact : contacts) {
            items.add(
                    new ContactListItem(
                            contact.getId(),
                            contact.getName(),
                            contact.getConnectionStatus(now),
                            contact.getDaysLeft(now)));
        }
        items.sort(MOST_URGENT_FIRST);
        return items;
    }
}
