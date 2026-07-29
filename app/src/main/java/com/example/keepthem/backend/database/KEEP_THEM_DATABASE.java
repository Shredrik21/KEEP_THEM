package com.example.keepthem.backend.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.keepthem.backend.models.Contact;
import com.example.keepthem.backend.models.Note;

@Database(entities = {Contact.class, Note.class}, version = 1)
public abstract class KEEP_THEM_DATABASE extends RoomDatabase {
    public static volatile KEEP_THEM_DATABASE instance;
    public abstract ContactDao contactDao();
    public abstract NoteDao noteDao();

    public static synchronized KEEP_THEM_DATABASE getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    KEEP_THEM_DATABASE.class,
                    "keep_them_database").build();
        }
        return instance;
    }
}
