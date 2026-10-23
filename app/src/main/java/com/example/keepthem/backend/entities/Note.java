package com.example.keepthem.backend.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {
    
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;
    
    @ColumnInfo(name = "title")
    private String title;
    
    @ColumnInfo(name = "description")
    private String description;
    
    @ColumnInfo(name = "type")
    private String type;
    
    @ColumnInfo(name = "notification_date")
    private long notificationDate;

    public Note(String title, String description, String type, long notificationDate) {
        this.title = title;
        this.description = description;
        this.type = type;
        this.notificationDate = notificationDate;
    }
    
    @Ignore
    public Note(int id, String title, String description, String type, long notificationDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.notificationDate = notificationDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getNotificationDate() {
        return notificationDate;
    }

    public void setNotificationDate(long notificationDate) {
        this.notificationDate = notificationDate;
    }
}
