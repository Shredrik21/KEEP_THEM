package com.example.keepthem.usecase.home;

import androidx.annotation.Nullable;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The day quota of Home (ADR-22): up to {@link #SIZE} people to talk to today, picked once a day
 * from the contacts whose limit is over or runs out today (developer 2026-10-30: "Тим раз в 3 дня
 * попадает в квоту именно на 3-й день") and kept for the whole day. A talk does not
 * bring in a new person; a deleted contact drops out; a new day picks a new quota. An empty pick is
 * not kept, so a contact that cools down later the same day still gets a quota.
 */
public final class DailyQuotaUseCase {

    /** At most this many people a day. */
    public static final int SIZE = 3;

    static final long DAY_MS = 24L * 60L * 60L * 1000L;

    /** Where the quota of the day is kept. */
    public interface Store {
        @Nullable
        Saved load();

        void save(Saved saved);
    }

    /** Quota picked for the day that starts at {@code day} (local midnight), in priority order. */
    public record Saved(long day, List<UUID> ids) {
        public Saved {
            ids = List.copyOf(ids);
        }
    }

    private final Store store;

    public DailyQuotaUseCase(Store store) {
        this.store = store;
    }

    /**
     * Ids of today's quota, most urgent first, only of contacts that still exist.
     *
     * @param interactions all talks; {@code null} while they are not loaded: then the quota is
     *     picked from the contacts alone and not kept
     * @param startOfDay local midnight of {@code now}
     */
    public List<UUID> quotaFor(
            List<Contact> contacts,
            @Nullable List<Interaction> interactions,
            long now,
            long startOfDay) {
        Saved saved = store.load();
        if (saved != null && saved.day() == startOfDay && !saved.ids().isEmpty()) {
            return present(saved.ids(), contacts);
        }
        List<UUID> picked =
                pick(contacts, interactions == null ? List.of() : interactions, now, startOfDay);
        if (interactions != null && !picked.isEmpty()) store.save(new Saved(startOfDay, picked));
        return picked;
    }

    /**
     * The {@link #SIZE} most urgent contacts whose limit ran out by the end of today, judged by
     * their last talk before midnight, or is over now; longest silence relative to the limit first,
     * ties by name.
     */
    public static List<UUID> pick(
            List<Contact> contacts, List<Interaction> interactions, long now, long startOfDay) {
        Map<UUID, Long> lastBefore = lastTalkBefore(interactions, startOfDay);
        List<Contact> candidates = new ArrayList<>();
        for (Contact contact : contacts) {
            Contact morning = asOfMorning(contact, lastBefore.get(contact.getId()), startOfDay);
            if (morning != null && isDue(morning, now, startOfDay)) {
                candidates.add(morning);
            } else if (isDue(contact, now, startOfDay)) {
                candidates.add(contact);
            }
        }
        candidates.sort(
                Comparator.comparingDouble((Contact c) -> -silence(c, now))
                        .thenComparing(Contact::getName, String.CASE_INSENSITIVE_ORDER));
        List<UUID> ids = new ArrayList<>();
        for (Contact contact : candidates) {
            if (ids.size() == SIZE) break;
            ids.add(contact.getId());
        }
        return ids;
    }

    /** CHILLY or COLD: not in touch. */
    public static boolean isOpen(ConnectionStatus status) {
        return status == ConnectionStatus.CHILLY || status == ConnectionStatus.COLD;
    }

    /**
     * The limit is over now or runs out before the end of the day that starts at {@code
     * startOfDay}: the contact belongs to today's quota.
     */
    public static boolean isDue(Contact contact, long now, long startOfDay) {
        long limitEnd = contact.getLastInteraction() + contact.getThresholdDays() * DAY_MS;
        return limitEnd <= Math.max(now, startOfDay + DAY_MS);
    }

    /** Silence relative to the limit, not cut at the limit. */
    static double silence(Contact contact, long now) {
        if (contact.getThresholdDays() <= 0) return 0;
        return (now - contact.getLastInteraction())
                / (double) (contact.getThresholdDays() * DAY_MS);
    }

    /** The contact as it was at midnight, or null when it had no talk before today. */
    @Nullable
    private static Contact asOfMorning(
            Contact contact, @Nullable Long lastBefore, long startOfDay) {
        long last;
        if (lastBefore != null) {
            last = lastBefore;
        } else if (contact.getLastInteraction() < startOfDay) {
            last = contact.getLastInteraction();
        } else {
            return null;
        }
        return new Contact(contact.getId(), contact.getName(), contact.getThresholdDays(), last);
    }

    private static Map<UUID, Long> lastTalkBefore(List<Interaction> interactions, long time) {
        Map<UUID, Long> last = new HashMap<>();
        for (Interaction talk : interactions) {
            if (talk.getTimestamp() < time) {
                last.merge(talk.getContactId(), talk.getTimestamp(), Math::max);
            }
        }
        return last;
    }

    private static List<UUID> present(List<UUID> ids, List<Contact> contacts) {
        Set<UUID> existing = new HashSet<>();
        for (Contact contact : contacts) existing.add(contact.getId());
        List<UUID> kept = new ArrayList<>();
        for (UUID id : ids) {
            if (existing.contains(id)) kept.add(id);
        }
        return kept;
    }
}
