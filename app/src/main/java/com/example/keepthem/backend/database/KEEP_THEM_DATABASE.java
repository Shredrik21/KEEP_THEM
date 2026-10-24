package com.example.keepthem.backend.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.keepthem.backend.channel.data.ContactChannelDao;
import com.example.keepthem.backend.channel.data.ContactChannelEntity;
import com.example.keepthem.backend.contact.data.ContactDao;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.interaction.data.InteractionDao;
import com.example.keepthem.backend.interaction.data.InteractionEntity;
import com.example.keepthem.backend.note.data.NoteDao;
import com.example.keepthem.backend.note.data.NoteEntity;

/** Every schema change: new version, hand-written Migration, migration test, DATA_MODEL.md. */
@Database(
        entities = {
            ContactEntity.class,
            InteractionEntity.class,
            NoteEntity.class,
            ContactChannelEntity.class
        },
        version = 3,
        exportSchema = true)
@TypeConverters({RoomTypeConverter.class})
public abstract class KEEP_THEM_DATABASE extends RoomDatabase {
    public static final String NAME = "keep_them_database";

    public static volatile KEEP_THEM_DATABASE instance;

    public abstract ContactDao contactDao();

    public abstract InteractionDao interactionDao();

    public abstract NoteDao noteDao();

    public abstract ContactChannelDao contactChannelDao();

    public static synchronized KEEP_THEM_DATABASE getInstance(Context context) {
        if (instance == null) {
            instance =
                    Room.databaseBuilder(
                                    context.getApplicationContext(), KEEP_THEM_DATABASE.class, NAME)
                            .addMigrations(new Migration2To3())
                            .build();
        }
        return instance;
    }
}
