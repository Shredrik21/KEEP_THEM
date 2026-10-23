package com.example.keepthem.frontend.activity_contacts;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;

/** Contacts screen state: list rows with the status computed once per update. */
public class ContactsViewModel extends ViewModel {
    private final LiveData<List<ContactListItem>> contacts;

    public ContactsViewModel(LiveData<List<Contact>> contacts, LongSupplier clock) {
        this.contacts = Transformations.map(contacts, list -> toItems(list, clock.getAsLong()));
    }

    public LiveData<List<ContactListItem>> getContacts() {
        return contacts;
    }

    private static List<ContactListItem> toItems(List<Contact> contacts, long now) {
        List<ContactListItem> items = new ArrayList<>();
        if (contacts == null) return items;
        for (Contact contact : contacts) {
            items.add(new ContactListItem(
                    contact.getId(), contact.getName(), contact.getConnectionStatus(now)));
        }
        return items;
    }
}
