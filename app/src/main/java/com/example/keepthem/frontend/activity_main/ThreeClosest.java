package com.example.keepthem.frontend.activity_main;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Names picked on first launch ("Выбери троих"): at most three, no blanks, no duplicates. */
public final class ThreeClosest {
    public static final int LIMIT = 3;

    private final List<String> names = new ArrayList<>();

    /** Adds a trimmed name; false when it is blank, already picked or three are chosen. */
    public boolean add(String name) {
        if (name == null || name.isBlank() || isFull()) return false;
        String trimmed = name.trim();
        for (String picked : names) {
            if (picked.toLowerCase(Locale.ROOT).equals(trimmed.toLowerCase(Locale.ROOT))) {
                return false;
            }
        }
        names.add(trimmed);
        return true;
    }

    public void remove(String name) {
        names.remove(name);
    }

    public boolean isFull() {
        return names.size() >= LIMIT;
    }

    public List<String> names() {
        return List.copyOf(names);
    }
}
