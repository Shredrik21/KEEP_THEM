package com.example.keepthem.frontend.activity_contacts;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.frontend.activity_main.StatusCounts;
import com.example.keepthem.frontend.helpers.ContactTexts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

/**
 * Contacts screen state: list rows with the status computed once per update, most urgent first
 * (longest silence relative to the limit, then by name), and the number of contacts per status for
 * the counters. The channel of each contact's newest interaction feeds the row's channel button.
 */
public class ContactsViewModel extends ViewModel {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private final MediatorLiveData<List<ContactListItem>> contacts = new MediatorLiveData<>();
    private final LiveData<StatusCounts> statusCounts;
    private List<Contact> lastContacts;
    private List<Interaction> lastInteractions = Collections.emptyList();
    private List<ContactChannel> lastChannels = Collections.emptyList();

    public ContactsViewModel(LiveData<List<Contact>> contacts, LongSupplier clock) {
        this(contacts, new MutableLiveData<>(Collections.emptyList()), clock);
    }

    public ContactsViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            LongSupplier clock) {
        this(contacts, interactions, new MutableLiveData<>(Collections.emptyList()), clock);
    }

    public ContactsViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            LiveData<List<ContactChannel>> channels,
            LongSupplier clock) {
        this.contacts.addSource(
                channels,
                list -> {
                    lastChannels = list == null ? Collections.emptyList() : list;
                    if (lastContacts != null) publish(clock.getAsLong());
                });
        this.contacts.addSource(
                contacts,
                list -> {
                    lastContacts = list;
                    publish(clock.getAsLong());
                });
        this.contacts.addSource(
                interactions,
                list -> {
                    lastInteractions = list == null ? Collections.emptyList() : list;
                    if (lastContacts != null) publish(clock.getAsLong());
                });
        // Counted from the published rows, so counters and lists never disagree.
        this.statusCounts = Transformations.map(this.contacts, ContactsViewModel::countStatuses);
    }

    private static StatusCounts countStatuses(List<ContactListItem> items) {
        List<ConnectionStatus> statuses = new ArrayList<>();
        for (ContactListItem item : items) statuses.add(item.getStatus());
        return StatusCounts.ofStatuses(statuses);
    }

    /** Recomputes statuses with the current time, e.g. when the app comes back after midnight. */
    public void refresh(long now) {
        if (lastContacts != null) publish(now);
    }

    public LiveData<List<ContactListItem>> getContacts() {
        return contacts;
    }

    public LiveData<StatusCounts> getStatusCounts() {
        return statusCounts;
    }

    private void publish(long now) {
        contacts.setValue(
                toItems(lastContacts, newestChannels(lastInteractions), savedChannels(), now));
    }

    /**
     * Channel of the newest interaction per contact; contacts whose newest one had none are absent.
     */
    static Map<UUID, ChannelType> newestChannels(List<Interaction> interactions) {
        Map<UUID, Interaction> newest = new HashMap<>();
        for (Interaction interaction : interactions) {
            Interaction known = newest.get(interaction.getContactId());
            if (known == null || interaction.getTimestamp() > known.getTimestamp()) {
                newest.put(interaction.getContactId(), interaction);
            }
        }
        Map<UUID, ChannelType> channels = new HashMap<>();
        for (Map.Entry<UUID, Interaction> entry : newest.entrySet()) {
            if (entry.getValue().getChannel() != null) {
                channels.put(entry.getKey(), entry.getValue().getChannel());
            }
        }
        return channels;
    }

    private Map<UUID, List<ContactChannel>> savedChannels() {
        Map<UUID, List<ContactChannel>> byContact = new HashMap<>();
        for (ContactChannel channel : lastChannels) {
            byContact.computeIfAbsent(channel.getContactId(), k -> new ArrayList<>()).add(channel);
        }
        return byContact;
    }

    /** The saved channel of the last used type, else the first one that opens an app. */
    static ContactChannel quickChannel(List<ContactChannel> saved, ChannelType lastUsed) {
        if (saved == null || saved.isEmpty()) return null;
        ContactChannel first = null;
        for (ContactChannel channel : saved) {
            if (channel.getType() == ChannelType.MEET) continue;
            if (channel.getType() == lastUsed) return channel;
            if (first == null) first = channel;
        }
        return first;
    }

    private static List<ContactListItem> toItems(
            List<Contact> contacts,
            Map<UUID, ChannelType> channels,
            Map<UUID, List<ContactChannel>> saved,
            long now) {
        List<ContactListItem> items = new ArrayList<>();
        if (contacts == null) return items;
        List<Contact> sorted = new ArrayList<>(contacts);
        sorted.sort(mostUrgentFirst(now));
        for (Contact contact : sorted) {
            items.add(
                    new ContactListItem(
                            contact.getId(),
                            contact.getName(),
                            contact.getConnectionStatus(now),
                            contact.getDaysLeft(now),
                            contact.getThresholdDays(),
                            Math.max(0, (now - contact.getLastInteraction()) / DAY_MS),
                            channels.get(contact.getId()),
                            contact.getLastInteraction(),
                            ContactTexts.isSameDay(contact.getLastInteraction(), now),
                            silence(contact, now),
                            quickChannel(
                                    saved.get(contact.getId()), channels.get(contact.getId()))));
        }
        return items;
    }

    /**
     * Silence relative to the limit, not cut at the limit: 20 days without a talk on a 7-day limit
     * comes before 9 days on a 7-day limit. Ties go by name.
     */
    static Comparator<Contact> mostUrgentFirst(long now) {
        return Comparator.comparingDouble((Contact c) -> -silence(c, now))
                .thenComparing(Contact::getName, String.CASE_INSENSITIVE_ORDER);
    }

    static double silence(Contact contact, long now) {
        if (contact.getThresholdDays() <= 0) return 0;
        return (now - contact.getLastInteraction())
                / (double) (contact.getThresholdDays() * DAY_MS);
    }
}
