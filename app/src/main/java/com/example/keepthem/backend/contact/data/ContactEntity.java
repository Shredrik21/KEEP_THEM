package com.example.keepthem.backend.contact.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity(tableName = "contacts")
public class ContactEntity {

    @PrimaryKey @NonNull public UUID id;

    @ColumnInfo(name = "name")
    public String name;

    /** Cache of the newest interaction; updated together with {@code interactions}. */
    @ColumnInfo(name = "last_interaction")
    public long lastInteraction;

    @ColumnInfo(name = "threshold_days")
    public int thresholdDays;

    public ContactEntity() {}
}
