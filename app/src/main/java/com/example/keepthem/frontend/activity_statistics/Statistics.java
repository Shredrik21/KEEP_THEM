package com.example.keepthem.frontend.activity_statistics;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.frontend.activity_main.StatusCounts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable statistics snapshot computed from the contact list at {@code now}. */
public final class Statistics {

    /** A contact past its limit, with how many days it is overdue. */
    public static final class Overdue {
        public final String name;
        public final long days;

        Overdue(String name, long days) {
            this.name = name;
            this.days = days;
        }
    }

    public static final int MISSING_LIMIT = 5;
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    public final int total;
    public final StatusCounts byStatus;
    public final int contactedLastWeek;
    public final int contactedLastMonth;
    public final List<Overdue> missingLongest;

    private Statistics(int total, StatusCounts byStatus, int week, int month, List<Overdue> missing) {
        this.total = total;
        this.byStatus = byStatus;
        this.contactedLastWeek = week;
        this.contactedLastMonth = month;
        this.missingLongest = Collections.unmodifiableList(missing);
    }

    public static Statistics of(List<Contact> contacts, long now) {
        List<Contact> list = contacts == null ? List.of() : contacts;
        int week = 0;
        int month = 0;
        List<long[]> overdue = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Contact contact : list) {
            long since = now - contact.getLastInteraction();
            if (since <= 7 * DAY_MS) week++;
            if (since <= 30 * DAY_MS) month++;
            if (contact.getConnectionStatus(now) == ConnectionStatus.COLD) {
                long days = (since - contact.getThresholdDays() * DAY_MS) / DAY_MS;
                overdue.add(new long[] {days, names.size()});
                names.add(contact.getName());
            }
        }
        overdue.sort((a, b) -> Long.compare(b[0], a[0]));
        List<Overdue> missing = new ArrayList<>();
        for (int i = 0; i < overdue.size() && i < MISSING_LIMIT; i++) {
            missing.add(new Overdue(names.get((int) overdue.get(i)[1]), overdue.get(i)[0]));
        }
        return new Statistics(list.size(), StatusCounts.of(list, now), week, month, missing);
    }
}
