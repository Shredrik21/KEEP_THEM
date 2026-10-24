package com.example.keepthem.usecase.contact;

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

    public static final String SAVE_ERROR = "Не удалось сохранить контакт";

    private static final String LOG_TAG = CreateContactUseCase.class.getSimpleName();
    private final ContactRepository contactRepository;
    private final LongSupplier clock;

    public CreateContactUseCase(ContactRepository contactRepository, LongSupplier clock) {
        this.contactRepository = contactRepository;
        this.clock = clock;
    }

    public void execute(String nameInput, String thresholdDaysInput, Listener listener) {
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
                        listener.onCreated();
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(LOG_TAG, "Не удалось сохранить контакт: " + nameInput, e);
                        listener.onFailed(SAVE_ERROR);
                    }
                });
    }
}
