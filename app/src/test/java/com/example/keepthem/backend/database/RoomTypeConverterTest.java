package com.example.keepthem.backend.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.Test;

public class RoomTypeConverterTest {

    @Test
    public void stringList_roundTrip() {
        ArrayList<String> list = new ArrayList<>(List.of("call", "sms", "привет"));

        String json = RoomTypeConverter.fromListToString(list);

        assertEquals(list, RoomTypeConverter.toStringToList(json));
    }

    @Test
    public void toStringToList_returnsEmptyListForNullOrEmpty() {
        assertTrue(RoomTypeConverter.toStringToList(null).isEmpty());
        assertTrue(RoomTypeConverter.toStringToList("").isEmpty());
    }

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
