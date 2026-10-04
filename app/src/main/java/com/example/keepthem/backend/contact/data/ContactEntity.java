package com.example.keepthem.backend.contact.data;


import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;


import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.UUID;

@Entity(tableName = "contacts")
public class ContactEntity {

    @PrimaryKey
    @NonNull
    public UUID id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "last_interaction")
    public long lastInteraction;

    @ColumnInfo(name = "threshold_days")
    public int thresholdDays;

    @ColumnInfo(name = "interaction_checker")
    public ArrayList<String> interactionHistory;

    public ContactEntity() {}
}
