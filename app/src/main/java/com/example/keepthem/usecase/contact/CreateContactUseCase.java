package com.example.keepthem.usecase.contact;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.note.domain.Note;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import android.util.Log;

import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.function.LongSupplier;

/**
 * Validates "add contact" form input and saves a new contact with the current time as last
 * interaction.
 */
public class CreateContactUseCase {

    public interface Listener {
        void onCreated();

        void onFailed(String error);
    }

    /** Writes channels and notes of a just created contact. */
    public interface ExtrasWriter {
        void write(
                List<ContactChannel> channels,
                List<Note> notes,
                ContactRepository.CallbackWrite callback);
    }

    public static final String SAVE_ERROR = "Не удалось сохранить контакт";
    public static final String EXTRAS_ERROR = "Контакт сохранён, но каналы или заметки — нет";
    public static final int HANDLE_MAX_LENGTH = 100;

    private static final String LOG_TAG = CreateContactUseCase.class.getSimpleName();
    private final ContactRepository contactRepository;
    private final LongSupplier clock;

    private final ExtrasWriter extrasWriter;

    public CreateContactUseCase(ContactRepository contactRepository, LongSupplier clock) {
        this(contactRepository, clock, null);
    }

    public CreateContactUseCase(
            ContactRepository contactRepository, LongSupplier clock, ExtrasWriter extrasWriter) {
        this.contactRepository = contactRepository;
        this.clock = clock;
        this.extrasWriter = extrasWriter;
    }

    public void execute(String nameInput, String thresholdDaysInput, Listener listener) {
        execute(nameInput, thresholdDaysInput, Map.of(), List.of(), listener);
    }

    /**
     * Same as above plus channel handles (blank ones are skipped, long ones cut) and note titles
     * from the form, saved after the contact.
     */
    public void execute(
            String nameInput,
            String thresholdDaysInput,
            Map<ChannelType, String> handles,
            List<String> noteTitles,
            Listener listener) {
        String error = ContactInputValidator.validate(nameInput, thresholdDaysInput);
        if (error != null) {
            Log.w(LOG_TAG, "Invalid contact input: " + error);
            listener.onFailed(error);
            return;
        }
        Contact contact =
                Contact.create(nameInput, Integer.parseInt(thresholdDaysInput), clock.getAsLong());
        contactRepository.createContact(
                contact,
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        saveExtras(contact, handles, noteTitles, listener);
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(LOG_TAG, "Не удалось сохранить контакт: " + nameInput, e);
                        listener.onFailed(SAVE_ERROR);
                    }
                });
    }

    private void saveExtras(
            Contact contact,
            Map<ChannelType, String> handles,
            List<String> noteTitles,
            Listener listener) {
        List<ContactChannel> channels = new ArrayList<>();
        for (Map.Entry<ChannelType, String> entry : handles.entrySet()) {
            String handle = entry.getValue() == null ? "" : entry.getValue().trim();
            if (handle.isEmpty()) continue;
            if (handle.length() > HANDLE_MAX_LENGTH) handle = handle.substring(0, HANDLE_MAX_LENGTH);
            channels.add(ContactChannel.create(contact.getId(), entry.getKey(), handle));
        }
        List<Note> notes = new ArrayList<>();
        for (String title : noteTitles) {
            if (title != null && !title.isBlank()) {
                notes.add(Note.create(contact.getId(), title.trim(), null, 0L));
            }
        }
        if (extrasWriter == null || (channels.isEmpty() && notes.isEmpty())) {
            listener.onCreated();
            return;
        }
        extrasWriter.write(
                channels,
                notes,
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        listener.onCreated();
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(LOG_TAG, "Не удалось сохранить каналы и заметки", e);
                        listener.onFailed(EXTRAS_ERROR);
                    }
                });
    }
}
