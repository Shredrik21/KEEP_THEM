package com.example.keepthem.backend.channel.domain;

import java.util.UUID;

/** A way to reach a contact: channel type plus handle (phone number, username, link). */
public final class ContactChannel {
    private final UUID id;
    private final UUID contactId;
    private final ChannelType type;
    private final String handle;

    public static ContactChannel create(UUID contactId, ChannelType type, String handle) {
        return new ContactChannel(UUID.randomUUID(), contactId, type, handle);
    }

    public ContactChannel(UUID id, UUID contactId, ChannelType type, String handle) {
        if (id == null) throw new IllegalArgumentException("id must not be null");
        if (contactId == null) throw new IllegalArgumentException("contactId must not be null");
        if (type == null) throw new IllegalArgumentException("type must not be null");
        if (handle == null || handle.isBlank())
            throw new IllegalArgumentException("handle must not be blank");
        this.id = id;
        this.contactId = contactId;
        this.type = type;
        this.handle = handle;
    }

    public UUID getId() {
        return id;
    }

    public UUID getContactId() {
        return contactId;
    }

    public ChannelType getType() {
        return type;
    }

    public String getHandle() {
        return handle;
    }
}
