package com.example.keepthem.reminders;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.domain.Contact;

import org.junit.Test;

import java.util.List;
import java.util.UUID;

public class CoolingDetectorTest {
    private static final long DAY = 24L * 60L * 60L * 1000L;
    private static final long START = 100L * DAY;

    @Test
    public void remindsAboutQuotaContactsNotTalkedToToday_inQuotaOrder() {
        Contact anna = Contact.create("Аня", 7, START - 10 * DAY);
        Contact kostya = Contact.create("Костя", 3, START - 5 * DAY);
        Contact other = Contact.create("Вне квоты", 7, START - 30 * DAY);

        List<Contact> remind =
                CoolingDetector.toRemind(
                        List.of(anna, kostya, other), List.of(kostya.getId(), anna.getId()), START);

        assertEquals(List.of(kostya, anna), remind);
    }

    @Test
    public void skipsQuotaContactAlreadyTalkedToToday() {
        Contact talked = Contact.create("Тим", 3, START + DAY / 2);
        Contact open = Contact.create("Аня", 7, START - 10 * DAY);

        List<Contact> remind =
                CoolingDetector.toRemind(
                        List.of(talked, open), List.of(talked.getId(), open.getId()), START);

        assertEquals(List.of(open), remind);
    }

    @Test
    public void quotaClosed_remindsNobody() {
        Contact talked = Contact.create("Тим", 3, START + DAY / 2);

        assertTrue(
                CoolingDetector.toRemind(List.of(talked), List.of(talked.getId()), START)
                        .isEmpty());
    }

    @Test
    public void deletedQuotaContact_isSkipped() {
        assertTrue(
                CoolingDetector.toRemind(List.of(), List.of(UUID.randomUUID()), START).isEmpty());
    }

    @Test
    public void handlesNullLists() {
        assertTrue(CoolingDetector.toRemind(null, null, START).isEmpty());
    }
}
