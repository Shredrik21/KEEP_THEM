package com.example.keepthem.backend;

import android.app.Application;
import android.content.Context;

import com.example.keepthem.backend.contact.data.ContactDao;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;
import com.example.keepthem.backend.entities.NoteDao;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class KEEP_THEM_APP extends Application {
    private static KEEP_THEM_DATABASE database;
    private static ContactRepository contactRepository;

    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();

    @Override
    public void onCreate() {
        super.onCreate();
        database = KEEP_THEM_DATABASE.getInstance(this);
        contactRepository = new ContactRepository(database.contactDao(), DB_EXECUTOR);
    }

    public static KEEP_THEM_DATABASE getDatabase() {
        return database;
    }

    public static ContactRepository getContactRepository(){return contactRepository;}
}
