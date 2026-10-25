package com.example.keepthem.frontend.activity_contacts;

import androidx.annotation.Nullable;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

import java.util.Objects;
import java.util.UUID;

/**
 * One row of the contacts list. Equality covers every displayed field, so DiffUtil can compare
 * rows.
 */
public final class ContactListItem {
    private final UUID id;
    private final String name;
    private final ConnectionStatus status;
    private final long daysLeft;
    private final int thresholdDays;
    private final long daysSince;
    @Nullable private final ChannelType lastChannel;
    private final long lastInteraction;
    private final boolean talkedToday;

    public ContactListItem(UUID id, String name, ConnectionStatus status, long daysLeft) {
        this(id, name, status, daysLeft, 0, 0, null, 0L, false);
    }

    public ContactListItem(
            UUID id,
            String name,
            ConnectionStatus status,
            long daysLeft,
            int thresholdDays,
            long daysSince,
            @Nullable ChannelType lastChannel,
            long lastInteraction,
            boolean talkedToday) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.daysLeft = daysLeft;
        this.thresholdDays = thresholdDays;
        this.daysSince = daysSince;
        this.lastChannel = lastChannel;
        this.lastInteraction = lastInteraction;
        this.talkedToday = talkedToday;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ConnectionStatus getStatus() {
        return status;
    }

    public long getDaysLeft() {
        return daysLeft;
    }

    /** Day limit; the avatar ring shows {@code daysLeft / thresholdDays}. */
    public int getThresholdDays() {
        return thresholdDays;
    }

    /** Whole days since the last interaction. */
    public long getDaysSince() {
        return daysSince;
    }

    /** Channel of the newest logged interaction; null when it had none or there is none. */
    @Nullable
    public ChannelType getLastChannel() {
        return lastChannel;
    }

    /** Last interaction time; restored by "Отменить". */
    public long getLastInteraction() {
        return lastInteraction;
    }

    /** A talk is already logged for this calendar day: the check button is off. */
    public boolean isTalkedToday() {
        return talkedToday;
    }

    /** CHILLY and COLD contacts go to the "waiting to hear from you" section. */
    public boolean isWaiting() {
        return status == ConnectionStatus.CHILLY || status == ConnectionStatus.COLD;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ContactListItem other)) return false;
        return id.equals(other.id)
                && name.equals(other.name)
                && status == other.status
                && daysLeft == other.daysLeft
                && thresholdDays == other.thresholdDays
                && daysSince == other.daysSince
                && lastChannel == other.lastChannel
                && lastInteraction == other.lastInteraction
                && talkedToday == other.talkedToday;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                id,
                name,
                status,
                daysLeft,
                thresholdDays,
                daysSince,
                lastChannel,
                lastInteraction,
                talkedToday);
    }
}
