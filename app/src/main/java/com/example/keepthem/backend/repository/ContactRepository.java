package com.example.keepthem.backend.repository;

import android.content.Context;

import com.example.keepthem.backend.contact.data.ContactDao;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.database.KEEP_THEM_DATABASE;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ContactRepository {
    private final ContactDao contactDao;

    public ContactRepository(Context context) {
        this.contactDao = KEEP_THEM_DATABASE.getInstance(context).contactDao();
    }
    public List<Contact> getAllContacts() {
        List<Contact> result = new ArrayList<>();
        for (ContactEntity contactEntity : contactDao.getAllContacts()) {
            result.add(ContactMapper.toDomain(contactEntity));
        }
        return result;
    }
    public Contact getContactById(UUID id) {
        ContactEntity contactEntity = contactDao.getContactById(id);
        return contactEntity == null ? null : ContactMapper.toDomain(contactEntity);
    }
    public void insertContact(Contact contact) {
        contactDao.insertContact(ContactMapper.toEntity(contact));
    }
    public void updateContact(Contact contact) {
        contactDao.updateContact(ContactMapper.toEntity(contact));
    }
    public void deleteContact(Contact contact) {
        contactDao.deleteContactById(contact.getId());
    }
    public void deleteContactById(UUID id) {
        contactDao.deleteContactById(id);
    }
}