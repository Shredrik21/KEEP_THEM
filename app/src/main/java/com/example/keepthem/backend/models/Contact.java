package com.example.keepthem.backend.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(tableName = "contacts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contact {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    @ColumnInfo(name = "name")
    private String name;
    
    @ColumnInfo(name = "phone")
    private String phone;

    @ColumnInfo(name = "telegram_id")
    private String telegram_id;

    @ColumnInfo(name = "color_associated_status")
    private String color_associated_status;
    
    @ColumnInfo(name = "last_interaction")
    private long lastInteraction;
    
    @ColumnInfo(name = "notes")
    private String notes;
}
