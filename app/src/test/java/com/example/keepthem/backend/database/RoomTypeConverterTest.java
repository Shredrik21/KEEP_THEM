package com.example.keepthem.backend.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.UUID;

public class RoomTypeConverterTest {

    @Test
    public void uuid_roundTrip() {
        UUID id = UUID.randomUUID();

        assertEquals(id, RoomTypeConverter.toStringToUuid(RoomTypeConverter.fromUuidToString(id)));
    }

    @Test
    public void uuid_nullAndEmptyMapToNull() {
        assertNull(RoomTypeConverter.fromUuidToString(null));
        assertNull(RoomTypeConverter.toStringToUuid(null));
        assertNull(RoomTypeConverter.toStringToUuid(""));
    }
}
