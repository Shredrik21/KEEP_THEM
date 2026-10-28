package com.example.keepthem.backend.contact.domain;

import java.util.UUID;

/**
 * A person to keep in touch with. {@code lastInteraction} caches the newest entry of the {@code
 * interactions} table, so status is computed without a join.
 */
public class Contact {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private final UUID id;
    private final String name;
    private final int thresholdDays;
    private final long lastInteraction;

    public static Contact create(String name, int thresholdDays, long lastInteraction) {
        return new Contact(UUID.randomUUID(), name, thresholdDays, lastInteraction);
    }

    public Contact(UUID id, String name, int thresholdDays, long lastInteraction) {
        if (id == null) throw new IllegalArgumentException("id must not be null");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("name must not be blank");
        if (thresholdDays < ContactRules.THRESHOLD_DAYS_MIN)
            throw new IllegalArgumentException(
                    "thresholdDays must be >= " + ContactRules.THRESHOLD_DAYS_MIN);

        this.id = id;
        this.name = name;
        this.lastInteraction = lastInteraction;
        this.thresholdDays = thresholdDays;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getThresholdDays() {
        return thresholdDays;
    }

    public long getLastInteraction() {
        return lastInteraction;
    }

    public ConnectionStatus getConnectionStatus() {
        return getConnectionStatus(System.currentTimeMillis());
    }

    /** Whole days until the limit runs out at {@code now}, rounded up; 0 once the limit is over. */
    public long getDaysLeft(long now) {
        long remaining = thresholdDays * DAY_MS - (now - lastInteraction);
        return remaining <= 0 ? 0 : (remaining + DAY_MS - 1) / DAY_MS;
    }

    public ConnectionStatus getConnectionStatus(long now) {
        long thresholdMs = thresholdDays * DAY_MS;
        long remaining = thresholdMs - (now - lastInteraction);
        if (remaining <= 0) return ConnectionStatus.COLD;
        if (now - lastInteraction < ContactRules.hotDays(thresholdDays) * DAY_MS) {
            return ConnectionStatus.HOT;
        }
        long percentage = remaining * 100 / thresholdMs;
        if (percentage >= 40) return ConnectionStatus.WARM;
        return ConnectionStatus.CHILLY;
    }
}
