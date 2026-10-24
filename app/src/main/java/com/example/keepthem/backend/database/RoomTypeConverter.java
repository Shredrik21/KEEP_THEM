package com.example.keepthem.backend.database;

import android.util.Log;

import androidx.room.TypeConverter;

import java.util.UUID;

public class RoomTypeConverter {

    private static final String roomTypeConverterLogTAG = RoomTypeConverter.class.toString();

    @TypeConverter
    public static String fromUuidToString(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }

    @TypeConverter
    public static UUID toStringToUuid(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        } else {
            try {
                return UUID.fromString(s);
            } catch (Exception e) {
                Log.e(roomTypeConverterLogTAG, "Cannot convert String to UUID" + s);
                return null;
            }
        }
    }
}
