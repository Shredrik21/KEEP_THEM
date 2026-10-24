package com.example.keepthem.backend.note.domain;

import java.util.UUID;

/** A note about a contact with a reminder date (epoch ms). */
public final class Note {
    private final UUID id;
    private final UUID contactId;
    private final String title;
    private final String description;
    private final long notificationDate;

    public static Note create(
            UUID contactId, String title, String description, long notificationDate) {
        return new Note(UUID.randomUUID(), contactId, title, description, notificationDate);
    }

    public Note(UUID id, UUID contactId, String title, String description, long notificationDate) {
        if (id == null) throw new IllegalArgumentException("id must not be null");
        if (contactId == null) throw new IllegalArgumentException("contactId must not be null");
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("title must not be blank");
        this.id = id;
        this.contactId = contactId;
        this.title = title;
        this.description = description;
        this.notificationDate = notificationDate;
    }

    public UUID getId() {
        return id;
    }

    public UUID getContactId() {
        return contactId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public long getNotificationDate() {
        return notificationDate;
    }
}
