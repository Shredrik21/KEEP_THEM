package com.example.keepthem.backend.channel.data;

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
        tableName = "contact_channels",
        foreignKeys =
                @ForeignKey(
                        entity = ContactEntity.class,
                        parentColumns = "id",
                        childColumns = "contact_id",
                        onDelete = ForeignKey.CASCADE),
        indices = @Index("contact_id"))
public class ContactChannelEntity {

    @PrimaryKey @NonNull public UUID id;

    @ColumnInfo(name = "contact_id")
    @NonNull
    public UUID contactId;

    @ColumnInfo(name = "type")
    @NonNull
    public ChannelType type;

    @ColumnInfo(name = "handle")
    @NonNull
    public String handle;

    public ContactChannelEntity() {}
}
