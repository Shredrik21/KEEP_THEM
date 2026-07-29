package com.example.keepthem.backend;

import android.app.Application;
import android.content.Context;

import com.example.keepthem.backend.database.ContactDao;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;
import com.example.keepthem.backend.database.NoteDao;

public class KEEP_THEM_APP extends Application {
    private static Context context;
    private static KEEP_THEM_DATABASE database;
    private static ContactDao contactDao;
    private static NoteDao noteDao;

    @Override
    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();
        database = KEEP_THEM_DATABASE.getInstance(context);
        contactDao = database.contactDao();
        noteDao = database.noteDao();
    }

    public static Context getContext() {
        return context;
    }

    public static KEEP_THEM_DATABASE getDatabase() {
        return database;
    }

    public static ContactDao getContactDao() {
        return contactDao;
    }
    
    public static NoteDao getNoteDao() {
        return noteDao;
    }
}
