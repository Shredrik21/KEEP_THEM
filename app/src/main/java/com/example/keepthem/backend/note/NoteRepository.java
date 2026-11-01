package com.example.keepthem.backend.note;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.keepthem.backend.note.data.NoteDao;
import com.example.keepthem.backend.note.data.NoteMapper;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.backend.repository.WriteRunner;

import java.util.List;
import java.util.UUID;

/** Notes of a contact, earliest reminder first. UI arrives in phase 5c. */
public class NoteRepository {
    private final NoteDao noteDao;
    private final WriteRunner writer;

    public NoteRepository(NoteDao noteDao, WriteRunner writer) {
        this.noteDao = noteDao;
        this.writer = writer;
    }

    public LiveData<List<Note>> observeForContact(UUID contactId) {
        return Transformations.map(noteDao.observeForContact(contactId), NoteMapper::toDomain);
    }

    /** Every note with a reminder, earliest first (Home marks the person and shows one). */
    public LiveData<List<Note>> observeWithReminder() {
        return Transformations.map(noteDao.observeWithReminder(), NoteMapper::toDomain);
    }

    public void insertNote(Note note, ContactRepository.CallbackWrite callback) {
        writer.run(() -> noteDao.insertNote(NoteMapper.toEntity(note)), callback);
    }

    public void updateNote(Note note, ContactRepository.CallbackWrite callback) {
        writer.run(() -> noteDao.updateNote(NoteMapper.toEntity(note)), callback);
    }

    public void deleteNoteById(UUID id, ContactRepository.CallbackWrite callback) {
        writer.run(() -> noteDao.deleteNoteById(id), callback);
    }
}
