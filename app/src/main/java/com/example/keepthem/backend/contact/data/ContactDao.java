package com.example.keepthem.backend.contact.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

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

        @Update
        void updateContact(ContactEntity contactEntity);

        @Delete
        void deleteContact(ContactEntity contactEntity);

        @Query("DELETE FROM contacts WHERE id = :id")
        void deleteContactById(UUID id);


}
