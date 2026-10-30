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

    /** Every talk, for the daily reminder job (it picks the Home quota when none is kept yet). */
    @Query("SELECT * FROM interactions")
    List<InteractionEntity> getAll();

    @Insert
    void insertInteraction(InteractionEntity interaction);

    /** Moves the cached {@code contacts.last_interaction} forward; an older timestamp leaves it. */
    @Query(
            "UPDATE contacts SET last_interaction = :timestamp"
                    + " WHERE id = :contactId AND last_interaction < :timestamp")
    void raiseLastInteraction(UUID contactId, long timestamp);

    @Query("DELETE FROM interactions WHERE id = :id")
    void deleteInteraction(UUID id);

    /**
     * Puts last_interaction back to the newer of the value before the undone talk and the newest
     * remaining talk, so an undo never hides a talk logged after it.
     */
    @Query(
            "UPDATE contacts SET last_interaction = MAX(:previous, COALESCE("
                    + "(SELECT MAX(timestamp) FROM interactions WHERE contact_id = :contactId), 0))"
                    + " WHERE id = :contactId")
    void restoreLastInteraction(UUID contactId, long previous);

    /**
     * Undo of {@link #recordInteraction}: deletes it and puts back the last_interaction the
     * contact had before, also for contacts whose history starts later than that value.
     */
    @Transaction
    default void undoInteraction(UUID id, UUID contactId, long previousLastInteraction) {
        deleteInteraction(id);
        restoreLastInteraction(contactId, previousLastInteraction);
    }

    /** Inserts the interaction and updates the contact's last_interaction cache atomically. */
    @Transaction
    default void recordInteraction(InteractionEntity interaction) {
        insertInteraction(interaction);
        raiseLastInteraction(interaction.contactId, interaction.timestamp);
    }
}
