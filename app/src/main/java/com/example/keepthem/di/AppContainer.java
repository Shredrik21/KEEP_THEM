package com.example.keepthem.di;

import android.content.Context;

import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.backend.KEEP_THEM_APP;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.usecase.contact.CreateContactUseCase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.LongSupplier;

/** Manual DI (ADR-2): builds the app's long-lived objects once and hands them out. Lives in {@link KEEP_THEM_APP}. */
public final class AppContainer {
    private final ContactRepository contactRepository;
    private final LongSupplier clock = System::currentTimeMillis;
    private final ViewModelProvider.Factory viewModelFactory;

    public AppContainer(Context context) {
        Context appContext = context.getApplicationContext();
        KEEP_THEM_DATABASE database = KEEP_THEM_DATABASE.getInstance(appContext);
        ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
        contactRepository = new ContactRepository(
                database.contactDao(), dbExecutor, appContext.getMainExecutor());
        viewModelFactory = new ViewModelFactory(contactRepository, clock);
    }

    /** The container of the running app; {@code context} is any context of this app. */
    public static AppContainer from(Context context) {
        return ((KEEP_THEM_APP) context.getApplicationContext()).getContainer();
    }

    public ContactRepository getContactRepository() {
        return contactRepository;
    }

    public CreateContactUseCase createContactUseCase() {
        return new CreateContactUseCase(contactRepository, clock);
    }

    public ViewModelProvider.Factory getViewModelFactory() {
        return viewModelFactory;
    }
}
