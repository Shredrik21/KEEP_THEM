package com.example.keepthem.frontend.activity_main;

import androidx.annotation.Nullable;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * What Home shows (redesign W, screens 1 and 2), computed from the database only.
 *
 * <ul>
 *   <li>{@link #open}: contacts whose ring is open now (CHILLY/COLD), longest silence relative to
 *       the limit first; the first one is the large card.
 *   <li>{@link #today}: contacts talked to today that were open at the start of the day; they light
 *       the segments of the day bar.
 *   <li>{@link #talkedToday}: everyone talked to today, newest talk first (screen 2).
 *   <li>goal M = |open| + |today|, done N = |today|.
 * </ul>
 */
public record HomeState(
        List<Item> open,
        List<Item> today,
        List<Item> talkedToday,
        int talksToday,
        boolean hasContacts) {

    static final long DAY_MS = 24L * 60L * 60L * 1000L;

    public HomeState {
        open = List.copyOf(open);
        today = List.copyOf(today);
        talkedToday = List.copyOf(talkedToday);
    }

    /** One contact on Home. */
    public record Item(
            UUID id,
            String name,
            ConnectionStatus status,
            long daysSilent,
            int limitDays,
            long lastInteraction,
            List<ContactChannel> channels,
            @Nullable ChannelType lastChannelToday) {

        public Item {
            channels = List.copyOf(channels);
        }
    }

    public static HomeState empty() {
        return new HomeState(List.of(), List.of(), List.of(), 0, false);
    }

    /** Segments of the day bar. */
    public int goal() {
        return open.size() + today.size();
    }

    /** Lit segments of the day bar. */
    public int done() {
        return today.size();
    }

    /** No open rings: screen 2 "Все на связи". */
    public boolean isAllGood() {
        return hasContacts && open.isEmpty();
    }

    /**
     * @param startOfDay local midnight of {@code now}; a talk at or after it is "today"
     */
    public static HomeState of(
            @Nullable List<Contact> contacts,
            @Nullable List<Interaction> interactions,
            @Nullable List<ContactChannel> channels,
            long now,
            long startOfDay) {
        if (contacts == null || contacts.isEmpty()) return empty();
        List<Interaction> history = interactions == null ? List.of() : interactions;
        Map<UUID, List<ContactChannel>> saved = byContact(channels);
        Map<UUID, Long> lastBeforeToday = new HashMap<>();
        Map<UUID, Interaction> firstToday = new HashMap<>();
        Map<UUID, Interaction> lastToday = new HashMap<>();
        int talksToday = 0;
        for (Interaction talk : history) {
            UUID id = talk.getContactId();
            long time = talk.getTimestamp();
            if (time < startOfDay) {
                lastBeforeToday.merge(id, time, Math::max);
                continue;
            }
            if (time > now) continue;
            talksToday++;
            Interaction first = firstToday.get(id);
            if (first == null || time < first.getTimestamp()) firstToday.put(id, talk);
            Interaction last = lastToday.get(id);
            if (last == null || time > last.getTimestamp()) lastToday.put(id, talk);
        }

        List<Contact> open = new ArrayList<>();
        List<Contact> today = new ArrayList<>();
        List<Contact> talked = new ArrayList<>();
        for (Contact contact : contacts) {
            if (isOpen(contact.getConnectionStatus(now))) open.add(contact);
            if (!lastToday.containsKey(contact.getId())) continue;
            talked.add(contact);
            Long before = lastBeforeToday.get(contact.getId());
            if (before != null && wasOpenAt(contact, before, startOfDay)) today.add(contact);
        }
        open.sort(mostUrgentFirst(now));
        today.sort(Comparator.comparingLong(c -> firstToday.get(c.getId()).getTimestamp()));
        talked.sort(
                Comparator.comparingLong((Contact c) -> -lastToday.get(c.getId()).getTimestamp()));
        return new HomeState(
                items(open, saved, lastToday, now),
                items(today, saved, lastToday, now),
                items(talked, saved, lastToday, now),
                talksToday,
                true);
    }

    static boolean isOpen(ConnectionStatus status) {
        return status == ConnectionStatus.CHILLY || status == ConnectionStatus.COLD;
    }

    /** The contact's status at the start of the day, judged by its last talk before it. */
    private static boolean wasOpenAt(Contact contact, long lastTalk, long startOfDay) {
        Contact morning =
                new Contact(
                        contact.getId(), contact.getName(), contact.getThresholdDays(), lastTalk);
        return isOpen(morning.getConnectionStatus(startOfDay));
    }

    /** Silence relative to the limit, not cut at the limit; ties go by name. */
    static Comparator<Contact> mostUrgentFirst(long now) {
        return Comparator.comparingDouble((Contact c) -> -silence(c, now))
                .thenComparing(Contact::getName, String.CASE_INSENSITIVE_ORDER);
    }

    static double silence(Contact contact, long now) {
        if (contact.getThresholdDays() <= 0) return 0;
        return (now - contact.getLastInteraction())
                / (double) (contact.getThresholdDays() * DAY_MS);
    }

    private static Map<UUID, List<ContactChannel>> byContact(
            @Nullable List<ContactChannel> channels) {
        Map<UUID, List<ContactChannel>> byContact = new HashMap<>();
        if (channels == null) return byContact;
        for (ContactChannel channel : channels) {
            byContact.computeIfAbsent(channel.getContactId(), k -> new ArrayList<>()).add(channel);
        }
        return byContact;
    }

    private static List<Item> items(
            List<Contact> contacts,
            Map<UUID, List<ContactChannel>> saved,
            Map<UUID, Interaction> lastToday,
            long now) {
        List<Item> items = new ArrayList<>();
        for (Contact contact : contacts) {
            Interaction talk = lastToday.get(contact.getId());
            items.add(
                    new Item(
                            contact.getId(),
                            contact.getName(),
                            contact.getConnectionStatus(now),
                            Math.max(0, (now - contact.getLastInteraction()) / DAY_MS),
                            contact.getThresholdDays(),
                            contact.getLastInteraction(),
                            saved.getOrDefault(contact.getId(), Collections.emptyList()),
                            talk == null ? null : talk.getChannel()));
        }
        return items;
    }
}
