package com.example.keepthem.backend.interaction.domain;

import com.example.keepthem.backend.channel.domain.ChannelType;

import java.util.UUID;

/**
 * One contact moment with a contact. {@code channel} and {@code comment} are optional (null): the
 * interaction written when a contact is created, and history migrated from v2, have no channel.
 */
public final class Interaction {
    private final UUID id;
    private final UUID contactId;
    private final long timestamp;
    private final ChannelType channel;
    private final String comment;

    public static Interaction create(
            UUID contactId, long timestamp, ChannelType channel, String comment) {
        return new Interaction(UUID.randomUUID(), contactId, timestamp, channel, comment);
    }

    public Interaction(
            UUID id, UUID contactId, long timestamp, ChannelType channel, String comment) {
        if (id == null) throw new IllegalArgumentException("id must not be null");
        if (contactId == null) throw new IllegalArgumentException("contactId must not be null");
        this.id = id;
        this.contactId = contactId;
        this.timestamp = timestamp;
        this.channel = channel;
        this.comment = comment;
    }

    public UUID getId() {
        return id;
    }

    public UUID getContactId() {
        return contactId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public ChannelType getChannel() {
        return channel;
    }

    public String getComment() {
        return comment;
    }
}
