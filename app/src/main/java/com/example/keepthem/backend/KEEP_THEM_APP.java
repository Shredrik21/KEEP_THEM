package com.example.keepthem.backend;

import android.app.Application;
import android.content.Context;

import com.example.keepthem.backend.database.ContactDao;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;

public class KEEP_THEM_APP extends Application {
    private static Context context;
    private static KEEP_THEM_DATABASE database;
    private static ContactDao contactDao;

    @Override
    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();
        database = KEEP_THEM_DATABASE.getInstance(context);
        contactDao = database.contactDao();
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
}

