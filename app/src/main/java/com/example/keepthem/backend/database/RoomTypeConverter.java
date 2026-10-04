package com.example.keepthem.backend.database;

import android.util.Log;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.UUID;

public class RoomTypeConverter {

    private static final String roomTypeConverterLogTAG = RoomTypeConverter.class.toString();

    private static final Gson gson = new Gson();

    @TypeConverter
    public static String fromListToString(ArrayList<String> list) {
        return gson.toJson(list);
    }

    @TypeConverter
    public static ArrayList<String> toStringToList(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<String>>() {}.getType();
        return gson.fromJson(json, type);
    }

    @TypeConverter
    public static String fromUuidToString(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }

    @TypeConverter
    public static UUID toStringToUuid(String s) {
        if(s == null || s.isEmpty()){
            return null;
        } else {
            try {
                return UUID.fromString(s);
            } catch (Exception e) {
                Log.e(roomTypeConverterLogTAG, "Cannot convert String to UUID" + s);
                return null; }
        }
    }
}
