package com.example.keepthem.frontend.activity_main;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Immutable number of contacts per {@link ConnectionStatus}, shown in the main screen circles. */
public final class StatusCounts {
    private final Map<ConnectionStatus, Integer> counts;

    private StatusCounts(Map<ConnectionStatus, Integer> counts) {
        this.counts = counts;
    }

    public static StatusCounts empty() {
        return new StatusCounts(new EnumMap<>(ConnectionStatus.class));
    }

    /** Counts {@code contacts} by status at {@code now}; a null list counts as empty. */
    public static StatusCounts of(List<Contact> contacts, long now) {
        Map<ConnectionStatus, Integer> counts = new EnumMap<>(ConnectionStatus.class);
        if (contacts != null) {
            for (Contact contact : contacts) {
                counts.merge(contact.getConnectionStatus(now), 1, Integer::sum);
            }
        }
        return new StatusCounts(counts);
    }

    public int get(ConnectionStatus status) {
        Integer count = counts.get(status);
        return count == null ? 0 : count;
    }
}
