package com.example.keepthem.backend.contact.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.Test;

public class ContactTest {

    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final int THRESHOLD_DAYS = 10;
    private static final long LAST = 1_000_000L;

    private static Contact contact() {
        return new Contact(UUID.randomUUID(), "Anna", THRESHOLD_DAYS, LAST, null);
    }

    /** Status when {@code percentLeft}% of the threshold is still remaining. */
    private static ConnectionStatus statusAtPercentLeft(int percentLeft) {
        long thresholdMs = THRESHOLD_DAYS * DAY_MS;
        long elapsed = thresholdMs * (100 - percentLeft) / 100;
        return contact().getConnectionStatus(LAST + elapsed);
    }

    @Test
    public void status_isHotRightAfterInteraction() {
        assertEquals(ConnectionStatus.HOT, contact().getConnectionStatus(LAST));
    }

    @Test
    public void status_isHotAtExactly80PercentLeft() {
        assertEquals(ConnectionStatus.HOT, statusAtPercentLeft(80));
    }

    @Test
    public void status_isWarmJustBelow80PercentLeft() {
        assertEquals(ConnectionStatus.WARM, statusAtPercentLeft(79));
    }

    @Test
    public void status_isWarmAtExactly40PercentLeft() {
        assertEquals(ConnectionStatus.WARM, statusAtPercentLeft(40));
    }

    @Test
    public void status_isChillyJustBelow40PercentLeft() {
        assertEquals(ConnectionStatus.CHILLY, statusAtPercentLeft(39));
    }

    @Test
    public void status_isColdWhenThresholdExpired() {
        assertEquals(ConnectionStatus.COLD, statusAtPercentLeft(0));
        assertEquals(
                ConnectionStatus.COLD, contact().getConnectionStatus(LAST + 2 * THRESHOLD_DAYS * DAY_MS));
    }

    @Test
    public void status_isChillyOneMillisecondBeforeExpiry() {
        long now = LAST + THRESHOLD_DAYS * DAY_MS - 1;
        assertEquals(ConnectionStatus.CHILLY, contact().getConnectionStatus(now));
    }

    @Test
    public void constructor_rejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Contact(null, "Anna", THRESHOLD_DAYS, LAST, null));
    }

    @Test
    public void constructor_rejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Contact(UUID.randomUUID(), " ", THRESHOLD_DAYS, LAST, null));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Contact(UUID.randomUUID(), null, THRESHOLD_DAYS, LAST, null));
    }

    @Test
    public void constructor_rejectsThresholdBelowMin() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new Contact(
                                UUID.randomUUID(), "Anna", ContactRules.THRESHOLD_DAYS_MIN - 1, LAST, null));
    }

    @Test
    public void constructor_copiesHistoryAndExposesItReadOnly() {
        List<String> history = new ArrayList<>(List.of("call"));
        Contact contact = new Contact(UUID.randomUUID(), "Anna", THRESHOLD_DAYS, LAST, history);

        history.add("sms");

        assertEquals(List.of("call"), contact.getInteractionHistory());
        assertThrows(
                UnsupportedOperationException.class, () -> contact.getInteractionHistory().add("x"));
    }

    @Test
    public void constructor_treatsNullHistoryAsEmpty() {
        assertTrue(contact().getInteractionHistory().isEmpty());
    }

    @Test
    public void create_generatesUniqueIds() {
        Contact first = Contact.create("Anna", THRESHOLD_DAYS, LAST);
        Contact second = Contact.create("Anna", THRESHOLD_DAYS, LAST);

        assertNotNull(first.getId());
        assertNotEquals(first.getId(), second.getId());
    }
}
