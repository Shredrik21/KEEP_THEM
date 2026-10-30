package com.example.keepthem.reminders;

import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reminder rule (2026-10-30, replaces "who cooled down since the last check"): at the daily
 * reminder time the app names the people of today's Home quota it has not talked to yet, in quota
 * order; a closed quota means silence. Plain Java, no Android.
 */
public final class CoolingDetector {

    private CoolingDetector() {}

    /**
     * Contacts of {@code quota} (ids, most urgent first) with no talk since {@code startOfDay}; ids
     * of deleted contacts are skipped.
     */
    public static List<Contact> toRemind(
            List<Contact> contacts, List<UUID> quota, long startOfDay) {
        List<Contact> result = new ArrayList<>();
        if (contacts == null || quota == null) return result;
        Map<UUID, Contact> byId = new HashMap<>();
        for (Contact contact : contacts) byId.put(contact.getId(), contact);
        for (UUID id : quota) {
            Contact contact = byId.get(id);
            if (contact != null && contact.getLastInteraction() < startOfDay) result.add(contact);
        }
        return result;
    }
}
