package com.example.keepthem.backend.interaction.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.data.ContactEntity;

import java.util.UUID;

@Entity(
        tableName = "interactions",
        foreignKeys =
                @ForeignKey(
                        entity = ContactEntity.class,
                        parentColumns = "id",
                        childColumns = "contact_id",
                        onDelete = ForeignKey.CASCADE),
        indices = @Index({"contact_id", "timestamp"}))
public class InteractionEntity {

    @PrimaryKey @NonNull public UUID id;

    @ColumnInfo(name = "contact_id")
    @NonNull
    public UUID contactId;

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    @ColumnInfo(name = "channel")
    public ChannelType channel;

    @ColumnInfo(name = "comment")
    public String comment;

    public InteractionEntity() {}
}
