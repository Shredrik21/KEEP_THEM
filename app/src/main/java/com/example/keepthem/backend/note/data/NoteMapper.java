package com.example.keepthem.backend.note.data;

import com.example.keepthem.backend.note.domain.Note;

import java.util.ArrayList;
import java.util.List;

public final class NoteMapper {
    private NoteMapper() {}

    public static Note toDomain(NoteEntity entity) {
        return new Note(
                entity.id,
                entity.contactId,
                entity.title,
                entity.description,
                entity.notificationDate);
    }

    public static NoteEntity toEntity(Note note) {
        NoteEntity entity = new NoteEntity();
        entity.id = note.getId();
        entity.contactId = note.getContactId();
        entity.title = note.getTitle();
        entity.description = note.getDescription();
        entity.notificationDate = note.getNotificationDate();
        return entity;
    }

    public static List<Note> toDomain(List<NoteEntity> entities) {
        List<Note> result = new ArrayList<>();
        if (entities == null) return result;
        for (NoteEntity entity : entities) result.add(toDomain(entity));
        return result;
    }
}
