package com.example.keepthem.backend.repository;

import android.content.Context;

import com.example.keepthem.backend.KEEP_THEM_APP;
import com.example.keepthem.backend.database.ContactDao;
import com.example.keepthem.backend.database.NoteDao;
import com.example.keepthem.backend.models.Contact;
import com.example.keepthem.backend.models.Note;

import java.util.List;

public class ContactRepository {
        private ContactDao contactDao;
        private NoteDao noteDao;

        public ContactRepository(Context context) {
            this.contactDao = KEEP_THEM_APP.getContactDao();
            this.noteDao = KEEP_THEM_APP.getNoteDao();
        }

        public void insertContact(Contact contact) {
            contactDao.insertContact(contact);
        }

        public List<Contact> getAllContacts() {
            return contactDao.getAllContacts();
        }

        public Contact getContactById(int id) {
            return contactDao.getContactById(id);
        }

        public void updateContact(Contact contact) {
            contactDao.updateContact(contact);
        }

        public void deleteContact(Contact contact) {
            contactDao.deleteContact(contact);
        }
        
        public void deleteContactById(int id){
            contactDao.deleteContactById(id);
        }
        
        // Note methods
        public void insertNote(Note note) {
            noteDao.insertNote(note);
        }

        public List<Note> getAllNotes() {
            return noteDao.getAllNotes();
        }

        public Note getNoteById(int id) {
            return noteDao.getNoteById(id);
        }

        public void updateNote(Note note) {
            noteDao.updateNote(note);
        }

        public void deleteNote(Note note) {
            noteDao.deleteNote(note);
        }
        
        public void deleteAllNotes() {
            noteDao.deleteAllNotes();
        }
}
