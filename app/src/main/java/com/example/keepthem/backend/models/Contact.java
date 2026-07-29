package com.example.keepthem.backend.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "contacts")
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

    /*Constructors*/
    public Contact() {}
    public Contact(String name, String phone, String telegram_id, String color_associated_status,
        long lastInteraction, String notes){
            this.name = name;
            this.phone = phone;
            this.telegram_id = telegram_id;
            this.color_associated_status = color_associated_status;
            this.lastInteraction = lastInteraction;
            this.notes = notes;
        }
    public Contact(String name, String phon, String color_associated_status,
        long lastInteraction, String notes) {
        this.name = name;
        this.phone = phone;
        this.color_associated_status = color_associated_status;
        this.lastInteraction = lastInteraction;
        this.notes = notes;
    }

    /*Getters*/
        public int getId () {
            return id;
        }
        public String getName () {
            return name;
        }
        public String getPhone () {
            return phone;
        }
        public String getTelegram_id () {
            return telegram_id;
        }
        public String getColor_associated_status () {
            return color_associated_status;
        }
        public long getLastInteraction () {
            return lastInteraction;
        }
        public String getNotes () {
            return notes;
    }

    /*Setters*/
        public void setId ( int id){
            this.id = id;
        }
        public void setName (String name){
            this.name = name;
        }
        public void setPhone (String phone){
            this.phone = phone;
        }
        public void setTelegram_id (String telegram_id){
            this.telegram_id = telegram_id;
        }
        public void setColor_associated_status (String color_associated_status){
            this.color_associated_status = color_associated_status;
        }
        public void setLastInteraction ( long lastInteraction){
            this.lastInteraction = lastInteraction;
        }
        public void setNotes (String notes){
            this.notes = notes;
    }
}
