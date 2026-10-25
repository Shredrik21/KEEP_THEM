package com.example.keepthem.frontend.activity_main;

import com.example.keepthem.frontend.activity_contacts.ContactListItem;

import java.util.ArrayList;
import java.util.List;

/** "Сегодня" on the first page: the most urgent people who are waiting to hear from you. */
public final class TodayPicker {
    public static final int LIMIT = 3;

    private TodayPicker() {}

    /** First {@code limit} waiting rows of a list already sorted most urgent first. */
    public static List<ContactListItem> pick(List<ContactListItem> sorted, int limit) {
        List<ContactListItem> today = new ArrayList<>();
        if (sorted == null) return today;
        for (ContactListItem item : sorted) {
            if (today.size() == limit) break;
            if (item.isWaiting()) today.add(item);
        }
        return today;
    }
}
