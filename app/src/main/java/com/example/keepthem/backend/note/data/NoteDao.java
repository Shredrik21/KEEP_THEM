package com.example.keepthem.backend.note.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
import java.util.UUID;

@Dao
public interface NoteDao {
    @Query("SELECT * FROM notes WHERE contact_id = :contactId ORDER BY notification_date ASC")
    List<NoteEntity> getForContact(UUID contactId);

    /** Notes with a reminder still ahead, to reschedule them when reminders are turned on. */
    @Query("SELECT * FROM notes WHERE notification_date > :now")
    List<NoteEntity> getUpcoming(long now);

    /** 1 while the note exists; the reminder worker checks it before showing anything. */
    @Query("SELECT COUNT(*) FROM notes WHERE id = :id")
    int countById(UUID id);

    @Query("SELECT * FROM notes WHERE contact_id = :contactId ORDER BY notification_date ASC")
    LiveData<List<NoteEntity>> observeForContact(UUID contactId);

    /** Every note with a reminder (set or already past), for the reminder marks on Home. */
    @Query("SELECT * FROM notes WHERE notification_date > 0 ORDER BY notification_date ASC")
    LiveData<List<NoteEntity>> observeWithReminder();

    @Insert
    void insertNote(NoteEntity note);

    @Update
    void updateNote(NoteEntity note);

    @Query("DELETE FROM notes WHERE id = :id")
    void deleteNoteById(UUID id);
}
