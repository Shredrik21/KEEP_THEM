package com.example.keepthem.backend.repository;

import android.os.Handler;
import android.os.Looper;

import com.example.keepthem.backend.contact.data.ContactDao;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

public class ContactRepository {

    public interface CallbackRead<R>{
        void onResult(R result);
        void onError(Exception e);
    }

    public interface  CallbackWrite{
        void onSuccess();
        void onError(Exception e);
    }
    private final ContactDao contactDao;
    private final ExecutorService io;
    private final Executor main;

    public ContactRepository(ContactDao contactDao, ExecutorService io) {
        this(contactDao, io, new Handler(Looper.getMainLooper())::post);
    }

    ContactRepository(ContactDao contactDao, ExecutorService io, Executor main) {
        this.contactDao = contactDao;
        this.io = io;
        this.main = main;
    }
    public void getAllContacts(CallbackRead<List<Contact>> callback){
        io.execute(() -> {
            try{
                List<Contact> contacts = mapAll(contactDao.getAllContacts());
                main.execute(() -> callback.onResult(contacts));
            } catch (Exception e){
                main.execute(() -> callback.onError(e));
            }
        });
    }

    public void getContactById(UUID id, CallbackRead<Contact> callback){
        io.execute(() -> {
            try{
                ContactEntity entity = contactDao.getContactById(id);
                Contact contact = entity == null ? null : ContactMapper.toDomain(entity);
                main.execute(() -> callback.onResult(contact));
            } catch(Exception e){
                main.execute(() -> callback.onError(e));
            }
        });
    }

    public void insertContact(Contact contact, CallbackWrite callback) {
        io.execute(() -> runWrite(
                () -> contactDao.insertContact(ContactMapper.toEntity(contact)), callback));
    }

    public void updateContact(Contact contact, CallbackWrite callback) {
        io.execute(() -> runWrite(
                () -> contactDao.updateContact(ContactMapper.toEntity(contact)), callback));
    }

    public void deleteContact(Contact contact, CallbackWrite callback) {
        deleteContactById(contact.getId(), callback);
    }
    public void deleteContactById(UUID id, CallbackWrite callback) {
        io.execute(() -> runWrite(() -> contactDao.deleteContactById(id), callback));
    }

    private void runWrite(Runnable work, CallbackWrite callback){
        try{
            work.run();
            main.execute(callback::onSuccess);
        } catch(Exception e){
            main.execute(() -> callback.onError(e));
        }
    }

    private List<Contact> mapAll(List<ContactEntity> entities){
        List<Contact> result = new ArrayList<>();
        if(entities == null) return result;
        for(ContactEntity entity : entities) result.add(ContactMapper.toDomain(entity));
        return result;
    }
}