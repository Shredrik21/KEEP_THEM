package com.example.keepthem.backend.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.keepthem.backend.contact.data.ContactDao;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.data.InteractionMapper;
import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

public class ContactRepository {

    public interface CallbackRead<R> {
        void onResult(R result);

        void onError(Exception e);
    }

    public interface CallbackWrite {
        void onSuccess();

        void onError(Exception e);
    }

    private final ContactDao contactDao;
    private final ExecutorService io;
    private final Executor main;
    private final WriteRunner writer;

    /**
     * @param main delivers callbacks; the app passes the main-thread executor, tests a direct one.
     */
    public ContactRepository(ContactDao contactDao, ExecutorService io, Executor main) {
        this.contactDao = contactDao;
        this.io = io;
        this.main = main;
        this.writer = new WriteRunner(io, main);
    }

    /** All contacts, re-emitted by Room on every table change; mapped on the main thread. */
    public LiveData<List<Contact>> observeAll() {
        return Transformations.map(contactDao.observeAll(), this::mapAll);
    }

    public void getAllContacts(CallbackRead<List<Contact>> callback) {
        io.execute(
                () -> {
                    try {
                        List<Contact> contacts = mapAll(contactDao.getAllContacts());
                        main.execute(() -> callback.onResult(contacts));
                    } catch (Exception e) {
                        main.execute(() -> callback.onError(e));
                    }
                });
    }

    public void getContactById(UUID id, CallbackRead<Contact> callback) {
        io.execute(
                () -> {
                    try {
                        ContactEntity entity = contactDao.getContactById(id);
                        Contact contact = entity == null ? null : ContactMapper.toDomain(entity);
                        main.execute(() -> callback.onResult(contact));
                    } catch (Exception e) {
                        main.execute(() -> callback.onError(e));
                    }
                });
    }

    /**
     * Saves a new contact and the first entry of its history (at {@code lastInteraction}, no
     * channel, marked {@link Interaction#start}) in one transaction.
     */
    public void createContact(Contact contact, CallbackWrite callback) {
        Interaction first = Interaction.start(contact.getId(), contact.getLastInteraction());
        writer.run(
                () ->
                        contactDao.insertContactWithFirstInteraction(
                                ContactMapper.toEntity(contact), InteractionMapper.toEntity(first)),
                callback);
    }

    public void updateContact(Contact contact, CallbackWrite callback) {
        writer.run(() -> contactDao.updateContact(ContactMapper.toEntity(contact)), callback);
    }

    public void deleteContact(Contact contact, CallbackWrite callback) {
        deleteContactById(contact.getId(), callback);
    }

    public void deleteContactById(UUID id, CallbackWrite callback) {
        writer.run(() -> contactDao.deleteContactById(id), callback);
    }

    private List<Contact> mapAll(List<ContactEntity> entities) {
        List<Contact> result = new ArrayList<>();
        if (entities == null) return result;
        for (ContactEntity entity : entities) result.add(ContactMapper.toDomain(entity));
        return result;
    }
}
