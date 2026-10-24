package com.example.keepthem.usecase.note;

import android.util.Log;

import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.UUID;

/** Notes CRUD from the contact screen: validates the title and writes through {@link Store}. */
public class SaveNoteUseCase {

    /** Write side of {@code NoteRepository}. */
    public interface Store {
        void insert(Note note, ContactRepository.CallbackWrite callback);

        void update(Note note, ContactRepository.CallbackWrite callback);

        void delete(UUID id, ContactRepository.CallbackWrite callback);
    }

    public interface Listener {
        void onSaved();

        void onFailed(String error);
    }

    public static final String TITLE_ERROR = "Введите текст заметки";
    public static final String SAVE_ERROR = "Не удалось сохранить заметку";
    public static final int TITLE_MAX_LENGTH = 200;

    /** Notes without a reminder date; reminders arrive in phase 6. */
    public static final long NO_REMINDER = 0L;

    private static final String LOG_TAG = SaveNoteUseCase.class.getSimpleName();

    private final Store store;

    public SaveNoteUseCase(Store store) {
        this.store = store;
    }

    public void create(UUID contactId, String title, long reminderAt, Listener listener) {
        String error = validate(title);
        if (error != null) {
            listener.onFailed(error);
            return;
        }
        store.insert(Note.create(contactId, title.trim(), null, reminderAt), callback(listener));
    }

    /** Replaces the title and reminder of {@code existing}, keeping its id and contact. */
    public void edit(Note existing, String title, long reminderAt, Listener listener) {
        String error = validate(title);
        if (error != null) {
            listener.onFailed(error);
            return;
        }
        Note updated =
                new Note(
                        existing.getId(),
                        existing.getContactId(),
                        title.trim(),
                        existing.getDescription(),
                        reminderAt);
        store.update(updated, callback(listener));
    }

    public void delete(UUID noteId, Listener listener) {
        store.delete(noteId, callback(listener));
    }

    static String validate(String title) {
        if (title == null || title.isBlank()) return TITLE_ERROR;
        if (title.trim().length() > TITLE_MAX_LENGTH) return TITLE_ERROR;
        return null;
    }

    private static ContactRepository.CallbackWrite callback(Listener listener) {
        return new ContactRepository.CallbackWrite() {
            @Override
            public void onSuccess() {
                listener.onSaved();
            }

            @Override
            public void onError(Exception e) {
                Log.e(LOG_TAG, "Не удалось сохранить заметку", e);
                listener.onFailed(SAVE_ERROR);
            }
        };
    }
}
