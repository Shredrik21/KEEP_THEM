package com.example.keepthem.backend.note.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.example.keepthem.backend.contact.data.ContactEntity;

import java.util.UUID;

@Entity(
        tableName = "notes",
        foreignKeys =
                @ForeignKey(
                        entity = ContactEntity.class,
                        parentColumns = "id",
                        childColumns = "contact_id",
                        onDelete = ForeignKey.CASCADE),
        indices = @Index("contact_id"))
public class NoteEntity {

    @PrimaryKey @NonNull public UUID id;

    @ColumnInfo(name = "contact_id")
    @NonNull
    public UUID contactId;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "notification_date")
    public long notificationDate;

    public NoteEntity() {}
}
