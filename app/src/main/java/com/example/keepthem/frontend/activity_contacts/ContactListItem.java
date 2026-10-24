package com.example.keepthem.frontend.activity_contacts;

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

    public ContactListItem(UUID id, String name, ConnectionStatus status, long daysLeft) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.daysLeft = daysLeft;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ContactListItem other)) return false;
        return id.equals(other.id)
                && name.equals(other.name)
                && status == other.status
                && daysLeft == other.daysLeft;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, status, daysLeft);
    }
}
