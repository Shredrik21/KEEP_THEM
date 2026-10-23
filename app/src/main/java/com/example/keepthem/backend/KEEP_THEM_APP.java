package com.example.keepthem.backend;

import android.app.Application;

import com.example.keepthem.di.AppContainer;

public class KEEP_THEM_APP extends Application {
    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
    }

    public AppContainer getContainer() {
        return container;
    }
}
