package com.example.keepthem.backend.contact.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

// TODO: 29.07.2026 Connectable part (Vk, calls, telegram)
public class Contact {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private final UUID id;
    private final String name;
    private final int thresholdDays;
    private final long lastInteraction;
    private final List<String> interactionHistory;


    public static Contact create(String name, int thresholdDays, long lastInteraction) {
        return new Contact(
                UUID.randomUUID(),
                name, thresholdDays, lastInteraction, null);
    }
    public Contact(UUID id, String name, int thresholdDays,
                   long lastInteraction, List<String> interactionHistory) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("name must not be blank");
        if (thresholdDays < ContactRules.THRESHOLD_DAYS_MIN)
            throw new IllegalArgumentException("thresholdDays must be >= " + ContactRules.THRESHOLD_DAYS_MIN);

        this.id = id;
        this.name = name;
        this.lastInteraction = lastInteraction;
        this.thresholdDays = thresholdDays;
        this.interactionHistory = interactionHistory != null
                ? new ArrayList<>(interactionHistory)
                : new ArrayList<>();
    }


    public UUID getId() { return id; }
    public String getName() { return name; }
    public int getThresholdDays() { return thresholdDays; }
    public long getLastInteraction() { return lastInteraction; }
    public List<String> getInteractionHistory() {
        return Collections.unmodifiableList(interactionHistory);
    }

    public ConnectionStatus getConnectionStatus() {
        return getConnectionStatus(System.currentTimeMillis());
    }

    public ConnectionStatus getConnectionStatus(long now) {
        long thresholdMs = thresholdDays * DAY_MS;
        long remaining = thresholdMs - (now - lastInteraction);
        if (remaining <= 0) return ConnectionStatus.COLD;
        long percentage = remaining * 100 / thresholdMs;
        if (percentage >= 80) return ConnectionStatus.HOT;
        if (percentage >= 40) return ConnectionStatus.WARM;
        return ConnectionStatus.CHILLY;
    }
}
