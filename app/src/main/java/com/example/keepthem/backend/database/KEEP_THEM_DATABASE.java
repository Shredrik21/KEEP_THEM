package com.example.keepthem.backend.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactDao;


@Database(entities = {ContactEntity.class}, version = 1)
@TypeConverters({RoomTypeConverter.class})

public abstract class KEEP_THEM_DATABASE extends RoomDatabase {
    public static volatile KEEP_THEM_DATABASE instance;
    public abstract ContactDao contactDao();

    public static synchronized KEEP_THEM_DATABASE getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            KEEP_THEM_DATABASE.class,
                            "keep_them_database")
                    // TODO: 26.08.2026 Реализовать migration вместо fallbackToDestructiveMigration()
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
