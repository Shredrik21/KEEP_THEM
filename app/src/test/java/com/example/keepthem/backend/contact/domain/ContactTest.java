package com.example.keepthem.backend.contact.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.util.UUID;

public class ContactTest {

    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final int THRESHOLD_DAYS = 10;
    private static final long LAST = 1_000_000L;

    private static Contact contact() {
        return new Contact(UUID.randomUUID(), "Anna", THRESHOLD_DAYS, LAST);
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
    public void status_staysHotForAThirdOfTheLimit() {
        // limit 10 days → HOT for round(10 / 3) = 3 days
        assertEquals(ConnectionStatus.HOT, contact().getConnectionStatus(LAST + 3 * DAY_MS - 1));
        assertEquals(ConnectionStatus.WARM, contact().getConnectionStatus(LAST + 3 * DAY_MS));
    }

    @Test
    public void hotDays_isAThirdOfTheLimitBetweenOneAndSevenDays() {
        assertEquals(1, ContactRules.hotDays(1));
        assertEquals(1, ContactRules.hotDays(3));
        assertEquals(2, ContactRules.hotDays(5));
        assertEquals(2, ContactRules.hotDays(7));
        assertEquals(5, ContactRules.hotDays(14));
        assertEquals(7, ContactRules.hotDays(30));
        assertEquals(7, ContactRules.hotDays(365));
    }

    @Test
    public void status_fiveDayLimit_isHotForTwoDays() {
        Contact five = new Contact(UUID.randomUUID(), "Anna", 5, LAST);
        assertEquals(ConnectionStatus.HOT, five.getConnectionStatus(LAST + 2 * DAY_MS - 1));
        assertEquals(ConnectionStatus.WARM, five.getConnectionStatus(LAST + 2 * DAY_MS));
    }

    @Test
    public void status_oneDayLimit_isHotUntilItRunsOut() {
        Contact daily = new Contact(UUID.randomUUID(), "Anna", 1, LAST);
        assertEquals(ConnectionStatus.HOT, daily.getConnectionStatus(LAST + DAY_MS - 1));
        assertEquals(ConnectionStatus.COLD, daily.getConnectionStatus(LAST + DAY_MS));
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
                ConnectionStatus.COLD,
                contact().getConnectionStatus(LAST + 2 * THRESHOLD_DAYS * DAY_MS));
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
                () -> new Contact(null, "Anna", THRESHOLD_DAYS, LAST));
    }

    @Test
    public void constructor_rejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Contact(UUID.randomUUID(), " ", THRESHOLD_DAYS, LAST));
        assertThrows(
                IllegalArgumentException.class,
                () -> new Contact(UUID.randomUUID(), null, THRESHOLD_DAYS, LAST));
    }

    @Test
    public void constructor_rejectsThresholdBelowMin() {
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new Contact(
                                UUID.randomUUID(),
                                "Anna",
                                ContactRules.THRESHOLD_DAYS_MIN - 1,
                                LAST));
    }

    @Test
    public void create_generatesUniqueIds() {
        Contact first = Contact.create("Anna", THRESHOLD_DAYS, LAST);
        Contact second = Contact.create("Anna", THRESHOLD_DAYS, LAST);

        assertNotNull(first.getId());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    public void getDaysLeft_roundsUpAndStopsAtZero() {
        assertEquals(THRESHOLD_DAYS, contact().getDaysLeft(LAST));
        assertEquals(THRESHOLD_DAYS, contact().getDaysLeft(LAST + 1));
        assertEquals(1, contact().getDaysLeft(LAST + THRESHOLD_DAYS * DAY_MS - 1));
        assertEquals(0, contact().getDaysLeft(LAST + THRESHOLD_DAYS * DAY_MS));
        assertEquals(0, contact().getDaysLeft(LAST + 2 * THRESHOLD_DAYS * DAY_MS));
    }
}
