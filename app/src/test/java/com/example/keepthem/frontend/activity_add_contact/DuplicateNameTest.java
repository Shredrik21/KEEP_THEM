package com.example.keepthem.frontend.activity_add_contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.keepthem.backend.contact.domain.Contact;

import org.junit.Test;

import java.util.List;
import java.util.UUID;

public class DuplicateNameTest {
    private static final Contact VAN = new Contact(UUID.randomUUID(), "Ван", 14, 0L);
    private static final Contact ANNA = new Contact(UUID.randomUUID(), "Аня Соколова", 7, 0L);
    private static final List<Contact> SAVED = List.of(VAN, ANNA);

    @Test
    public void sameName_anyCase_isFound() {
        assertEquals(VAN, DuplicateName.find(SAVED, "ван"));
        assertEquals(VAN, DuplicateName.find(SAVED, "ВАН"));
        assertEquals(ANNA, DuplicateName.find(SAVED, "  аня соколова "));
    }

    @Test
    public void partOfAName_isNotADuplicate() {
        assertNull(DuplicateName.find(SAVED, "Ва"));
        assertNull(DuplicateName.find(SAVED, "Аня"));
    }

    @Test
    public void blankOrMissing_findsNothing() {
        assertNull(DuplicateName.find(SAVED, "   "));
        assertNull(DuplicateName.find(SAVED, null));
        assertNull(DuplicateName.find(null, "Ван"));
    }
}
