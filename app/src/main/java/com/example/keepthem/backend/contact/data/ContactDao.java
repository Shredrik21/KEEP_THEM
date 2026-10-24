package com.example.keepthem.backend.contact.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.keepthem.backend.interaction.data.InteractionEntity;

import java.util.List;
import java.util.UUID;

@Dao
public interface ContactDao {
    @Query("SELECT * FROM contacts")
    List<ContactEntity> getAllContacts();

    @Query("SELECT * FROM contacts")
    LiveData<List<ContactEntity>> observeAll();

    @Query("SELECT * FROM contacts WHERE id = :id")
    ContactEntity getContactById(UUID id);

    @Insert
    void insertContact(ContactEntity contactEntity);

    @Insert
    void insertInteraction(InteractionEntity interactionEntity);

    /** A new contact and the interaction that starts its history, in one transaction. */
    @Transaction
    default void insertContactWithFirstInteraction(
            ContactEntity contactEntity, InteractionEntity firstInteraction) {
        insertContact(contactEntity);
        insertInteraction(firstInteraction);
    }

    @Update
    void updateContact(ContactEntity contactEntity);

    @Delete
    void deleteContact(ContactEntity contactEntity);

    /** Room deletes the contact's interactions, notes and channels by FK CASCADE. */
    @Query("DELETE FROM contacts WHERE id = :id")
    void deleteContactById(UUID id);
}
