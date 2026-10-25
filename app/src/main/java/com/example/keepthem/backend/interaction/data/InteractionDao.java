package com.example.keepthem.backend.interaction.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;
import java.util.UUID;

@Dao
public interface InteractionDao {
    @Query("SELECT * FROM interactions WHERE contact_id = :contactId ORDER BY timestamp DESC")
    List<InteractionEntity> getForContact(UUID contactId);

    @Query("SELECT * FROM interactions WHERE contact_id = :contactId ORDER BY timestamp DESC")
    LiveData<List<InteractionEntity>> observeForContact(UUID contactId);

    @Query("SELECT * FROM interactions WHERE timestamp >= :since")
    LiveData<List<InteractionEntity>> observeSince(long since);

    @Insert
    void insertInteraction(InteractionEntity interaction);

    /** Moves the cached {@code contacts.last_interaction} forward; an older timestamp leaves it. */
    @Query(
            "UPDATE contacts SET last_interaction = :timestamp"
                    + " WHERE id = :contactId AND last_interaction < :timestamp")
    void raiseLastInteraction(UUID contactId, long timestamp);

    @Query("DELETE FROM interactions WHERE id = :id")
    void deleteInteraction(UUID id);

    /** Sets the cached last_interaction to the newest remaining interaction, if any. */
    @Query(
            "UPDATE contacts SET last_interaction ="
                    + " (SELECT MAX(timestamp) FROM interactions WHERE contact_id = :contactId)"
                    + " WHERE id = :contactId"
                    + " AND EXISTS (SELECT 1 FROM interactions WHERE contact_id = :contactId)")
    void recomputeLastInteraction(UUID contactId);

    /** Undo of {@link #recordInteraction}: deletes it and moves the cache back. */
    @Transaction
    default void undoInteraction(UUID id, UUID contactId) {
        deleteInteraction(id);
        recomputeLastInteraction(contactId);
    }

    /** Inserts the interaction and updates the contact's last_interaction cache atomically. */
    @Transaction
    default void recordInteraction(InteractionEntity interaction) {
        insertInteraction(interaction);
        raiseLastInteraction(interaction.contactId, interaction.timestamp);
    }
}
