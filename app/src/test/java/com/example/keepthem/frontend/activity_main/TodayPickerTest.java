package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.activity_contacts.ContactListItem;

import org.junit.Test;

import java.util.List;
import java.util.UUID;

public class TodayPickerTest {

    private static ContactListItem item(String name, ConnectionStatus status) {
        return new ContactListItem(UUID.randomUUID(), name, status, 0);
    }

    @Test
    public void pick_keepsOnlyWaitingContactsInOrderUpToLimit() {
        List<ContactListItem> sorted =
                List.of(
                        item("Anna", ConnectionStatus.COLD),
                        item("Boris", ConnectionStatus.HOT),
                        item("Vera", ConnectionStatus.CHILLY),
                        item("Gleb", ConnectionStatus.COLD),
                        item("Dina", ConnectionStatus.COLD));

        List<ContactListItem> today = TodayPicker.pick(sorted, TodayPicker.LIMIT);

        assertEquals(3, today.size());
        assertEquals("Anna", today.get(0).getName());
        assertEquals("Vera", today.get(1).getName());
        assertEquals("Gleb", today.get(2).getName());
    }

    @Test
    public void pick_emptyWhenEveryoneIsInTouchOrListIsNull() {
        assertTrue(TodayPicker.pick(List.of(item("Anna", ConnectionStatus.WARM)), 3).isEmpty());
        assertTrue(TodayPicker.pick(null, 3).isEmpty());
    }
}
