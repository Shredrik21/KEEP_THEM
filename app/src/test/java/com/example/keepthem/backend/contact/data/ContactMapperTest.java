package com.example.keepthem.backend.contact.data;

import static org.junit.Assert.assertEquals;

import com.example.keepthem.backend.contact.domain.Contact;
import java.util.UUID;
import org.junit.Test;

public class ContactMapperTest {

    @Test
    public void toEntity_copiesAllFields() {
        Contact contact = new Contact(UUID.randomUUID(), "Anna", 7, 123L);

        ContactEntity entity = ContactMapper.toEntity(contact);

        assertEquals(contact.getId(), entity.id);
        assertEquals("Anna", entity.name);
        assertEquals(7, entity.thresholdDays);
        assertEquals(123L, entity.lastInteraction);
    }

    @Test
    public void roundTrip_preservesContact() {
        Contact contact = new Contact(UUID.randomUUID(), "Boris", 30, 456L);

        Contact restored = ContactMapper.toDomain(ContactMapper.toEntity(contact));

        assertEquals(contact.getId(), restored.getId());
        assertEquals(contact.getName(), restored.getName());
        assertEquals(contact.getThresholdDays(), restored.getThresholdDays());
        assertEquals(contact.getLastInteraction(), restored.getLastInteraction());
    }
}
