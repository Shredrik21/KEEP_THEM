package com.example.keepthem.frontend.contact_detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.domain.Note;

import java.util.List;
import java.util.UUID;
import java.util.function.LongSupplier;

/** Contact screen state: the contact (null once deleted), its status, history, notes, channels. */
public class ContactDetailViewModel extends ViewModel {

    /** Immutable header of the screen. */
    public static final class Header {
        public final Contact contact;
        public final ConnectionStatus status;
        public final long daysLeft;

        Header(Contact contact, ConnectionStatus status, long daysLeft) {
            this.contact = contact;
            this.status = status;
            this.daysLeft = daysLeft;
        }
    }

    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private final LiveData<Header> header;
    private final LiveData<List<Interaction>> history;
    private final LiveData<List<Note>> notes;
    private final LiveData<List<ContactChannel>> channels;

    public ContactDetailViewModel(
            UUID contactId,
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> history,
            LiveData<List<Note>> notes,
            LiveData<List<ContactChannel>> channels,
            LongSupplier clock) {
        this.header = Transformations.map(contacts, list -> toHeader(find(list, contactId), clock.getAsLong()));
        this.history = history;
        this.notes = notes;
        this.channels = channels;
    }

    public LiveData<Header> getHeader() {
        return header;
    }

    public LiveData<List<Interaction>> getHistory() {
        return history;
    }

    public LiveData<List<Note>> getNotes() {
        return notes;
    }

    public LiveData<List<ContactChannel>> getChannels() {
        return channels;
    }

    static Contact find(List<Contact> contacts, UUID id) {
        if (contacts == null) return null;
        for (Contact contact : contacts) {
            if (contact.getId().equals(id)) return contact;
        }
        return null;
    }

    static Header toHeader(Contact contact, long now) {
        if (contact == null) return null;
        long left = contact.getThresholdDays() * DAY_MS - (now - contact.getLastInteraction());
        long daysLeft = left <= 0 ? 0 : (left + DAY_MS - 1) / DAY_MS;
        return new Header(contact, contact.getConnectionStatus(now), daysLeft);
    }
}
