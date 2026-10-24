package com.example.keepthem.backend.database;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the v2 history column {@code contacts.interaction_checker} (Gson JSON of {@code
 * List<String>}) for {@link Migration2To3}. Never throws: bad data must not break the upgrade.
 *
 * <p>Rules: a numeric item is an epoch-ms timestamp; any other non-blank item becomes a comment
 * dated {@code lastInteraction}; null, blank, broken or non-array JSON gives no items. A contact
 * left without history gets one entry at {@code lastInteraction}, the same entry that creating a
 * contact writes in v3.
 */
final class InteractionHistoryParser {

    record Entry(long timestamp, String comment) {}

    private static final Gson GSON = new Gson();
    private static final Type LIST_TYPE = new TypeToken<List<String>>() {}.getType();

    private InteractionHistoryParser() {}

    static List<Entry> parse(String json, long lastInteraction) {
        List<Entry> entries = new ArrayList<>();
        for (String item : readItems(json)) {
            if (item == null || item.isBlank()) continue;
            Long timestamp = parseTimestamp(item);
            entries.add(
                    timestamp != null
                            ? new Entry(timestamp, null)
                            : new Entry(lastInteraction, item.strip()));
        }
        if (entries.isEmpty() && lastInteraction > 0) {
            entries.add(new Entry(lastInteraction, null));
        }
        return entries;
    }

    private static List<String> readItems(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            List<String> items = GSON.fromJson(json, LIST_TYPE);
            return items == null ? List.of() : items;
        } catch (JsonParseException e) {
            return List.of();
        }
    }

    private static Long parseTimestamp(String item) {
        try {
            long value = Long.parseLong(item.strip());
            return value > 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
