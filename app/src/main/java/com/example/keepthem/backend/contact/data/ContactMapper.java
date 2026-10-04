package com.example.keepthem.backend.contact.data;

import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;

public class ContactMapper {
    private ContactMapper(){}

    public static Contact toDomain(ContactEntity contactEntity){
        return new Contact(contactEntity.id, contactEntity.name, contactEntity.thresholdDays,
                contactEntity.lastInteraction, contactEntity.interactionHistory);
    }

    public static ContactEntity toEntity(Contact contact){
        ContactEntity contactEntity = new ContactEntity();
        contactEntity.id = contact.getId();
        contactEntity.name = contact.getName();
        contactEntity.thresholdDays = contact.getThresholdDays();
        contactEntity.lastInteraction = contact.getLastInteraction();
        contactEntity.interactionHistory = new ArrayList<>(contact.getInteractionHistory());
        return contactEntity;
    }

}
