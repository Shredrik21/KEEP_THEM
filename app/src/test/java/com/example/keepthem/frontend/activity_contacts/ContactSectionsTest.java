package com.example.keepthem.frontend.activity_contacts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;

import org.junit.Test;

import java.util.List;
import java.util.UUID;

/** Two sections of the W contacts list and the search over them (spec, screen 3). */
public class ContactSectionsTest {

    private static ContactListItem item(String name, ConnectionStatus status, long lastTalk) {
        return new ContactListItem(
                UUID.randomUUID(), name, status, 0, 7, 0, null, lastTalk, false, 0d, null);
    }

    @Test
    public void openContacts_keepTheIncomingUrgencyOrder() {
        ContactListItem cold = item("Костя", ConnectionStatus.COLD, 1);
        ContactListItem chilly = item("Лена", ConnectionStatus.CHILLY, 5);

        ContactSections sections = ContactSections.of(List.of(cold, chilly), "");

        assertEquals(List.of(cold, chilly), sections.open);
        assertTrue(sections.closed.isEmpty());
    }

    @Test
    public void closedContacts_freshestTalkFirst() {
        ContactListItem older = item("Лёша", ConnectionStatus.WARM, 100);
        ContactListItem newer = item("Мама", ConnectionStatus.HOT, 300);
        ContactListItem middle = item("Бабушка", ConnectionStatus.HOT, 200);

        ContactSections sections = ContactSections.of(List.of(older, newer, middle), "");

        assertEquals(List.of(newer, middle, older), sections.closed);
        assertTrue(sections.open.isEmpty());
    }

    @Test
    public void search_ignoresCaseAndYo() {
        assertTrue(ContactSections.matches("Алёна", "алена"));
        assertTrue(ContactSections.matches("Алена", "АЛЁ"));
        assertTrue(ContactSections.matches("Дима Соколов", "сокол"));
        assertFalse(ContactSections.matches("Мама", "папа"));
    }

    @Test
    public void blankQuery_matchesEveryone() {
        assertTrue(ContactSections.matches("Костя", "   "));
        assertTrue(ContactSections.matches("Костя", null));
    }

    @Test
    public void search_filtersBothSections() {
        ContactListItem kostya = item("Костя", ConnectionStatus.COLD, 1);
        ContactListItem mama = item("Мама", ConnectionStatus.HOT, 2);

        ContactSections sections = ContactSections.of(List.of(kostya, mama), "мам");

        assertTrue(sections.open.isEmpty());
        assertEquals(List.of(mama), sections.closed);
        assertFalse(sections.isEmpty());
        assertTrue(ContactSections.of(List.of(kostya, mama), "оля").isEmpty());
    }
}
