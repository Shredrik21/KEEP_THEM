package com.example.keepthem.usecase.contact;

import android.util.Log;

import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.UUID;

/** Edits name and day limit of a contact (same validation as the add form) or deletes it. */
public class UpdateContactUseCase {

    public interface Listener {
        void onDone();

        void onFailed(String error);
    }

    public static final String SAVE_ERROR = "Не удалось сохранить контакт";
    private static final String LOG_TAG = UpdateContactUseCase.class.getSimpleName();

    private final ContactRepository contactRepository;

    /** Runs after a contact is deleted, e.g. to cancel its note reminders. */
    public interface OnDeleted {
        void onDeleted(UUID contactId);
    }

    private OnDeleted onDeleted = id -> {};

    public UpdateContactUseCase(ContactRepository contactRepository, OnDeleted onDeleted) {
        this(contactRepository);
        this.onDeleted = onDeleted;
    }

    public UpdateContactUseCase(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    /** Keeps id and {@code lastInteraction}, so the history is not touched. */
    public void update(
            Contact existing, String nameInput, String thresholdDaysInput, Listener listener) {
        String error = ContactInputValidator.validate(nameInput, thresholdDaysInput);
        if (error != null) {
            listener.onFailed(error);
            return;
        }
        Contact updated =
                new Contact(
                        existing.getId(),
                        nameInput,
                        Integer.parseInt(thresholdDaysInput),
                        existing.getLastInteraction());
        contactRepository.updateContact(updated, callback(listener));
    }

    /** History, notes and channels go with the contact (foreign keys with CASCADE). */
    public void delete(Contact contact, Listener listener) {
        contactRepository.deleteContactById(
                contact.getId(),
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        onDeleted.onDeleted(contact.getId());
                        listener.onDone();
                    }

                    @Override
                    public void onError(Exception e) {
                        callback(listener).onError(e);
                    }
                });
    }

    private static ContactRepository.CallbackWrite callback(Listener listener) {
        return new ContactRepository.CallbackWrite() {
            @Override
            public void onSuccess() {
                listener.onDone();
            }

            @Override
            public void onError(Exception e) {
                Log.e(LOG_TAG, "Не удалось изменить контакт", e);
                listener.onFailed(SAVE_ERROR);
            }
        };
    }
}
