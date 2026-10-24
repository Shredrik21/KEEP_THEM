package com.example.keepthem.reminders;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;
import java.util.List;

/**
 * Reminder rule (phase 6): a contact is reported once, when its status crossed into CHILLY or
 * COLD between the previous check and now. Plain Java, no Android.
 */
public final class CoolingDetector {

    private CoolingDetector() {}

    public static List<Contact> cooledDown(List<Contact> contacts, long lastCheck, long now) {
        List<Contact> result = new ArrayList<>();
        if (contacts == null) return result;
        for (Contact contact : contacts) {
            ConnectionStatus before = contact.getConnectionStatus(lastCheck);
            ConnectionStatus after = contact.getConnectionStatus(now);
            if (after.ordinal() > before.ordinal() && isCool(after)) result.add(contact);
        }
        return result;
    }

    static boolean isCool(ConnectionStatus status) {
        return status == ConnectionStatus.CHILLY || status == ConnectionStatus.COLD;
    }
}
