package com.example.keepthem.usecase.note;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.Test;

public class SaveNoteUseCaseTest {
    private final UUID contactId = UUID.randomUUID();
    private final List<Note> inserted = new ArrayList<>();
    private final List<Note> updated = new ArrayList<>();
    private final List<UUID> deleted = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private int saved;

    private final SaveNoteUseCase useCase = new SaveNoteUseCase(new SaveNoteUseCase.Store() {
        @Override
        public void insert(Note note, ContactRepository.CallbackWrite callback) {
            inserted.add(note);
            callback.onSuccess();
        }

        @Override
        public void update(Note note, ContactRepository.CallbackWrite callback) {
            updated.add(note);
            callback.onSuccess();
        }

        @Override
        public void delete(UUID id, ContactRepository.CallbackWrite callback) {
            deleted.add(id);
            callback.onSuccess();
        }
    });

    private final SaveNoteUseCase.Listener listener = new SaveNoteUseCase.Listener() {
        @Override
        public void onSaved() {
            saved++;
        }

        @Override
        public void onFailed(String error) {
            errors.add(error);
        }
    };

    @Test
    public void create_insertsTrimmedNote() {
        useCase.create(contactId, "  купить книгу ", SaveNoteUseCase.NO_REMINDER, listener);

        assertEquals(1, saved);
        assertEquals("купить книгу", inserted.get(0).getTitle());
        assertEquals(contactId, inserted.get(0).getContactId());
    }

    @Test
    public void create_rejectsBlankTitle() {
        useCase.create(contactId, "  ", SaveNoteUseCase.NO_REMINDER, listener);

        assertEquals(List.of(SaveNoteUseCase.TITLE_ERROR), errors);
        assertTrue(inserted.isEmpty());
    }

    @Test
    public void edit_keepsIdAndContact() {
        Note existing = Note.create(contactId, "old", "desc", 5L);

        useCase.edit(existing, "new", 7L, listener);

        Note result = updated.get(0);
        assertEquals(existing.getId(), result.getId());
        assertEquals(contactId, result.getContactId());
        assertEquals("new", result.getTitle());
        assertEquals("desc", result.getDescription());
        assertEquals(7L, result.getNotificationDate());
    }

    @Test
    public void delete_passesId() {
        UUID id = UUID.randomUUID();
        useCase.delete(id, listener);
        assertEquals(List.of(id), deleted);
    }
}
