package com.example.keepthem.frontend.activity_main;

import androidx.annotation.Nullable;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.usecase.home.DailyQuotaUseCase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What Home shows (redesign W, screens 1 and 2, day quota of ADR-22), computed from the database
 * and today's quota only.
 *
 * <ul>
 *   <li>{@link #open}: people of today's quota not talked to yet, most urgent first; the first one
 *       is the large card.
 *   <li>{@link #today}: people of today's quota talked to today, first talk first; they light the
 *       segments of the day bar.
 *   <li>{@link #talkedToday}: everyone talked to today, newest talk first (screen 2).
 *   <li>goal M = quota size = |open| + |today|, done N = |today|.
 *   <li>{@link #othersOpen}: someone outside the quota is not in touch now (picks the title of a
 *       closed quota, docs/design/texts.md 3.1).
 *   <li>{@link #loaded}: false until Room has answered; then nothing is drawn, so the first-run
 *       block never flashes before the contacts arrive.
 * </ul>
 */
public record HomeState(
        List<Item> open,
        List<Item> today,
        List<Item> talkedToday,
        int talksToday,
        boolean hasContacts,
        boolean othersOpen,
        boolean loaded) {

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

    /** Before the first answer from Room: Home draws nothing. */
    public static HomeState loading() {
        return new HomeState(List.of(), List.of(), List.of(), 0, false, false, false);
    }

    /** Room answered with no contacts: the first-run screen. */
    public static HomeState empty() {
        return new HomeState(List.of(), List.of(), List.of(), 0, false, false, true);
    }

    /** Segments of the day bar. */
    public int goal() {
        return open.size() + today.size();
    }

    /** Lit segments of the day bar. */
    public int done() {
        return today.size();
    }

    /** Nobody left in today's quota: screen 2 (quota closed, or nobody to talk to). */
    public boolean isAllGood() {
        return hasContacts && open.isEmpty();
    }

    /** Room answered and there are no contacts yet: the first-run block. */
    public boolean isFirstRun() {
        return loaded && !hasContacts;
    }

    /** Everyone of a non-empty quota was talked to today. */
    public boolean isQuotaClosed() {
        return isAllGood() && !today.isEmpty();
    }

    /** With a quota picked afresh instead of the kept one (previews, tests). */
    public static HomeState of(
            @Nullable List<Contact> contacts,
            @Nullable List<Interaction> interactions,
            @Nullable List<ContactChannel> channels,
            long now,
            long startOfDay) {
        List<UUID> quota =
                DailyQuotaUseCase.pick(
                        contacts == null ? List.of() : contacts,
                        interactions == null ? List.of() : interactions,
                        now,
                        startOfDay);
        return of(contacts, interactions, channels, quota, now, startOfDay);
    }

    /**
     * @param quota ids of today's quota, most urgent first ({@link DailyQuotaUseCase})
     * @param startOfDay local midnight of {@code now}; a talk at or after it is "today"
     */
    public static HomeState of(
            @Nullable List<Contact> contacts,
            @Nullable List<Interaction> interactions,
            @Nullable List<ContactChannel> channels,
            List<UUID> quota,
            long now,
            long startOfDay) {
        if (contacts == null) return loading();
        if (contacts.isEmpty()) return empty();
        List<Interaction> history = interactions == null ? List.of() : interactions;
        Map<UUID, List<ContactChannel>> saved = byContact(channels);
        Map<UUID, Interaction> firstToday = new HashMap<>();
        Map<UUID, Interaction> lastToday = new HashMap<>();
        int talksToday = 0;
        for (Interaction talk : history) {
            long time = talk.getTimestamp();
            if (time < startOfDay || time > now) continue;
            talksToday++;
            UUID id = talk.getContactId();
            Interaction first = firstToday.get(id);
            if (first == null || time < first.getTimestamp()) firstToday.put(id, talk);
            Interaction last = lastToday.get(id);
            if (last == null || time > last.getTimestamp()) lastToday.put(id, talk);
        }

        Set<UUID> inQuota = new HashSet<>(quota);
        Map<UUID, Contact> byId = new HashMap<>();
        List<Contact> talked = new ArrayList<>();
        boolean othersOpen = false;
        for (Contact contact : contacts) {
            byId.put(contact.getId(), contact);
            if (lastToday.containsKey(contact.getId())) talked.add(contact);
            if (!inQuota.contains(contact.getId())
                    && DailyQuotaUseCase.isOpen(contact.getConnectionStatus(now))) {
                othersOpen = true;
            }
        }
        List<Contact> open = new ArrayList<>();
        List<Contact> today = new ArrayList<>();
        for (UUID id : quota) {
            Contact contact = byId.get(id);
            if (contact == null) continue;
            if (lastToday.containsKey(id)) today.add(contact);
            else open.add(contact);
        }
        today.sort(Comparator.comparingLong(c -> firstToday.get(c.getId()).getTimestamp()));
        talked.sort(
                Comparator.comparingLong((Contact c) -> -lastToday.get(c.getId()).getTimestamp()));
        return new HomeState(
                items(open, saved, lastToday, now),
                items(today, saved, lastToday, now),
                items(talked, saved, lastToday, now),
                talksToday,
                true,
                othersOpen,
                true);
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
