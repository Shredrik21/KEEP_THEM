package com.example.keepthem.di;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.backend.HomeQuotaPrefs;
import com.example.keepthem.backend.KEEP_THEM_APP;
import com.example.keepthem.backend.channel.ContactChannelRepository;
import com.example.keepthem.backend.channel.data.ContactChannelMapper;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;
import com.example.keepthem.backend.interaction.InteractionRepository;
import com.example.keepthem.backend.interaction.data.InteractionMapper;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.NoteRepository;
import com.example.keepthem.backend.note.data.NoteMapper;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.backend.repository.WriteRunner;
import com.example.keepthem.frontend.contact_detail.ContactDetailViewModel;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.usecase.contact.CreateContactUseCase;
import com.example.keepthem.usecase.contact.UpdateContactUseCase;
import com.example.keepthem.usecase.home.DailyQuotaUseCase;
import com.example.keepthem.usecase.interaction.LogInteractionUseCase;
import com.example.keepthem.usecase.note.SaveNoteUseCase;

import java.util.List;
import java.util.UUID;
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
    private final KEEP_THEM_DATABASE database;
    private final WriteRunner writer;
    private final Context appContext;

    public AppContainer(Context context) {
        appContext = context.getApplicationContext();
        database = KEEP_THEM_DATABASE.getInstance(appContext);
        ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
        Executor mainExecutor = appContext.getMainExecutor();
        writer = new WriteRunner(dbExecutor, mainExecutor);
        contactRepository = new ContactRepository(database.contactDao(), dbExecutor, mainExecutor);
        interactionRepository = new InteractionRepository(database.interactionDao(), writer);
        noteRepository = new NoteRepository(database.noteDao(), writer);
        contactChannelRepository =
                new ContactChannelRepository(database.contactChannelDao(), writer);
        viewModelFactory =
                new ViewModelFactory(
                        contactRepository,
                        interactionRepository,
                        contactChannelRepository,
                        noteRepository,
                        new DailyQuotaUseCase(HomeQuotaPrefs.of(appContext)),
                        AppSettings.of(appContext).startMarksSince(clock.getAsLong()),
                        clock);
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
        return new CreateContactUseCase(this::createContactAtomically, clock);
    }

    public LogInteractionUseCase logInteractionUseCase() {
        return new LogInteractionUseCase(
                interactionRepository::recordInteraction,
                interactionRepository::removeInteraction,
                clock);
    }

    public UpdateContactUseCase updateContactUseCase() {
        return new UpdateContactUseCase(
                contactRepository, id -> ReminderScheduler.cancelContactNotes(appContext, id));
    }

    /** Note writes also (re)schedule or cancel the note reminder (phase 6). */
    public SaveNoteUseCase saveNoteUseCase() {
        return new SaveNoteUseCase(
                new SaveNoteUseCase.Store() {
                    @Override
                    public void insert(Note note, ContactRepository.CallbackWrite callback) {
                        noteRepository.insertNote(note, thenSchedule(note, callback));
                    }

                    @Override
                    public void update(Note note, ContactRepository.CallbackWrite callback) {
                        noteRepository.updateNote(note, thenSchedule(note, callback));
                    }

                    @Override
                    public void delete(UUID id, ContactRepository.CallbackWrite callback) {
                        ReminderScheduler.cancelNote(appContext, id.toString());
                        noteRepository.deleteNoteById(id, callback);
                    }
                });
    }

    private ContactRepository.CallbackWrite thenSchedule(
            Note note, ContactRepository.CallbackWrite callback) {
        return new ContactRepository.CallbackWrite() {
            @Override
            public void onSuccess() {
                ReminderScheduler.scheduleNote(appContext, note, clock.getAsLong());
                callback.onSuccess();
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        };
    }

    /** Factory for the contact screen, bound to one contact id. */
    public ViewModelProvider.Factory contactDetailViewModelFactory(UUID contactId) {
        return new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T)
                        new ContactDetailViewModel(
                                contactId,
                                contactRepository.observeAll(),
                                interactionRepository.observeForContact(contactId),
                                noteRepository.observeForContact(contactId),
                                contactChannelRepository.observeForContact(contactId),
                                clock);
            }
        };
    }

    /** Contact, its first talk (if any), channels and notes in one transaction. */
    private void createContactAtomically(
            Contact contact,
            Interaction firstTalk,
            List<ContactChannel> channels,
            List<Note> notes,
            ContactRepository.CallbackWrite callback) {
        writer.run(
                () ->
                        database.runInTransaction(
                                () -> {
                                    database.contactDao()
                                            .insertContact(ContactMapper.toEntity(contact));
                                    if (firstTalk != null) {
                                        database.interactionDao()
                                                .insertInteraction(
                                                        InteractionMapper.toEntity(firstTalk));
                                    }
                                    for (ContactChannel channel : channels) {
                                        database.contactChannelDao()
                                                .insertChannel(
                                                        ContactChannelMapper.toEntity(channel));
                                    }
                                    for (Note note : notes) {
                                        database.noteDao().insertNote(NoteMapper.toEntity(note));
                                    }
                                }),
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        // Notes from the add form may carry a reminder (2026-10-30).
                        for (Note note : notes) {
                            ReminderScheduler.scheduleNote(appContext, note, clock.getAsLong());
                        }
                        callback.onSuccess();
                    }

                    @Override
                    public void onError(Exception e) {
                        callback.onError(e);
                    }
                });
    }

    /** Channels and notes from the add form, in one transaction after the contact is saved. */
    private void writeContactExtras(
            List<ContactChannel> channels,
            List<Note> notes,
            ContactRepository.CallbackWrite callback) {
        writer.run(
                () ->
                        database.runInTransaction(
                                () -> {
                                    for (ContactChannel channel : channels) {
                                        database.contactChannelDao()
                                                .insertChannel(
                                                        ContactChannelMapper.toEntity(channel));
                                    }
                                    for (Note note : notes)
                                        database.noteDao().insertNote(NoteMapper.toEntity(note));
                                }),
                callback);
    }

    public ViewModelProvider.Factory getViewModelFactory() {
        return viewModelFactory;
    }
}
