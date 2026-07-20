package com.example.keepthem.backend.repository;

import android.content.Context;

import com.example.keepthem.backend.KEEP_THEM_APP;
import com.example.keepthem.backend.database.ContactDao;
import com.example.keepthem.backend.models.Contact;

import java.util.List;

public class ContactRepository {
        private ContactDao contactDao;

        public ContactRepository(Context context) {
            this.contactDao = KEEP_THEM_APP.getContactDao();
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
}
