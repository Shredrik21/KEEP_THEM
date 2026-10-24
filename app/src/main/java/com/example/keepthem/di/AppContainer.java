package com.example.keepthem.di;

import android.content.Context;

import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.backend.KEEP_THEM_APP;
import com.example.keepthem.backend.channel.ContactChannelRepository;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;
import com.example.keepthem.backend.interaction.InteractionRepository;
import com.example.keepthem.backend.note.NoteRepository;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.backend.repository.WriteRunner;
import com.example.keepthem.usecase.contact.CreateContactUseCase;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.LongSupplier;

/**
 * Manual DI (ADR-2): builds the app's long-lived objects once and hands them out. Lives in {@link
 * KEEP_THEM_APP}.
 */
public final class AppContainer {
    private final ContactRepository contactRepository;
    private final InteractionRepository interactionRepository;
    private final NoteRepository noteRepository;
    private final ContactChannelRepository contactChannelRepository;
    private final LongSupplier clock = System::currentTimeMillis;
    private final ViewModelProvider.Factory viewModelFactory;

    public AppContainer(Context context) {
        Context appContext = context.getApplicationContext();
        KEEP_THEM_DATABASE database = KEEP_THEM_DATABASE.getInstance(appContext);
        ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
        Executor mainExecutor = appContext.getMainExecutor();
        WriteRunner writer = new WriteRunner(dbExecutor, mainExecutor);
        contactRepository = new ContactRepository(database.contactDao(), dbExecutor, mainExecutor);
        interactionRepository = new InteractionRepository(database.interactionDao(), writer);
        noteRepository = new NoteRepository(database.noteDao(), writer);
        contactChannelRepository =
                new ContactChannelRepository(database.contactChannelDao(), writer);
        viewModelFactory = new ViewModelFactory(contactRepository, clock);
    }

    /** The container of the running app; {@code context} is any context of this app. */
    public static AppContainer from(Context context) {
        return ((KEEP_THEM_APP) context.getApplicationContext()).getContainer();
    }

    public ContactRepository getContactRepository() {
        return contactRepository;
    }

    public InteractionRepository getInteractionRepository() {
        return interactionRepository;
    }

    public NoteRepository getNoteRepository() {
        return noteRepository;
    }

    public ContactChannelRepository getContactChannelRepository() {
        return contactChannelRepository;
    }

    public CreateContactUseCase createContactUseCase() {
        return new CreateContactUseCase(contactRepository, clock);
    }

    public ViewModelProvider.Factory getViewModelFactory() {
        return viewModelFactory;
    }
}
