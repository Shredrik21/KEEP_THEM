package com.example.keepthem.backend.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.keepthem.backend.models.Contact;

    @Database(entities = {Contact.class}, version = 1)
    public abstract class KEEP_THEM_DATABASE extends RoomDatabase {
        public static volatile KEEP_THEM_DATABASE instance;
        public abstract ContactDao contactDao();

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
