package com.example.keepthem.backend.contact.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.domain.Contact;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.Test;

public class ContactMapperTest {

    @Test
    public void toEntity_copiesAllFields() {
        Contact contact = new Contact(UUID.randomUUID(), "Anna", 7, 123L, List.of("call"));

        ContactEntity entity = ContactMapper.toEntity(contact);

        assertEquals(contact.getId(), entity.id);
        assertEquals("Anna", entity.name);
        assertEquals(7, entity.thresholdDays);
        assertEquals(123L, entity.lastInteraction);
        assertEquals(List.of("call"), entity.interactionHistory);
    }

    @Test
    public void roundTrip_preservesContact() {
        Contact contact = new Contact(UUID.randomUUID(), "Boris", 30, 456L, List.of("a", "b"));

        Contact restored = ContactMapper.toDomain(ContactMapper.toEntity(contact));

        assertEquals(contact.getId(), restored.getId());
        assertEquals(contact.getName(), restored.getName());
        assertEquals(contact.getThresholdDays(), restored.getThresholdDays());
        assertEquals(contact.getLastInteraction(), restored.getLastInteraction());
        assertEquals(contact.getInteractionHistory(), restored.getInteractionHistory());
    }

    @Test
    public void toDomain_treatsNullHistoryAsEmpty() {
        ContactEntity entity = new ContactEntity();
        entity.id = UUID.randomUUID();
        entity.name = "Vera";
        entity.thresholdDays = 5;
        entity.interactionHistory = null;

        assertTrue(ContactMapper.toDomain(entity).getInteractionHistory().isEmpty());
    }

    @Test
    public void toEntity_historyIsIndependentCopy() {
        Contact contact =
                new Contact(UUID.randomUUID(), "Anna", 7, 0L, new ArrayList<>(List.of("call")));

        ContactEntity entity = ContactMapper.toEntity(contact);
        entity.interactionHistory.add("sms");

        assertEquals(List.of("call"), contact.getInteractionHistory());
    }
}
