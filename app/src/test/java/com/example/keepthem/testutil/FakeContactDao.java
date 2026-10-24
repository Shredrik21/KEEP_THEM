package com.example.keepthem.testutil;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.keepthem.backend.contact.data.ContactDao;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.interaction.data.InteractionEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** In-memory {@link ContactDao}. {@link #observed} is driven by the test, not by writes. */
public class FakeContactDao implements ContactDao {
    public List<ContactEntity> entities = new ArrayList<>();
    public final List<InteractionEntity> interactions = new ArrayList<>();
    public final MutableLiveData<List<ContactEntity>> observed = new MutableLiveData<>();

    @Override
    public List<ContactEntity> getAllContacts() {
        return entities;
    }

    @Override
    public LiveData<List<ContactEntity>> observeAll() {
        return observed;
    }

    @Override
    public ContactEntity getContactById(UUID id) {
        for (ContactEntity entity : entities) {
            if (entity.id.equals(id)) return entity;
        }
        return null;
    }

    @Override
    public void insertContact(ContactEntity contactEntity) {
        entities.add(contactEntity);
    }

    @Override
    public void insertInteraction(InteractionEntity interactionEntity) {
        interactions.add(interactionEntity);
    }

    @Override
    public void updateContact(ContactEntity contactEntity) {
        deleteContactById(contactEntity.id);
        entities.add(contactEntity);
    }

    @Override
    public void deleteContact(ContactEntity contactEntity) {
        deleteContactById(contactEntity.id);
    }

    @Override
    public void deleteContactById(UUID id) {
        entities.removeIf(entity -> entity.id.equals(id));
    }
}
