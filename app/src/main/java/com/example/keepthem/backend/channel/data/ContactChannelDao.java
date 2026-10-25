package com.example.keepthem.backend.channel.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;
import java.util.UUID;

@Dao
public interface ContactChannelDao {
    @Query("SELECT * FROM contact_channels WHERE contact_id = :contactId")
    List<ContactChannelEntity> getForContact(UUID contactId);

    @Query("SELECT * FROM contact_channels WHERE contact_id = :contactId")
    LiveData<List<ContactChannelEntity>> observeForContact(UUID contactId);

    /** Every saved channel, for the channel buttons of the contact rows. */
    @Query("SELECT * FROM contact_channels")
    LiveData<List<ContactChannelEntity>> observeAll();

    @Insert
    void insertChannel(ContactChannelEntity channel);

    @Query("DELETE FROM contact_channels WHERE id = :id")
    void deleteChannelById(UUID id);
}
