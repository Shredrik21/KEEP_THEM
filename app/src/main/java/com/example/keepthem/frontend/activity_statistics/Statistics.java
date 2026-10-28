package com.example.keepthem.frontend.activity_statistics;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.frontend.activity_main.StatusCounts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Immutable statistics snapshot computed from contacts and their interactions at {@code now}. */
public final class Statistics {

    /**
     * A contact with a number of days: overdue days for "missing", days since the last talk for
     * "nice to talk". Only the past: the statistics never forecast (redesign W).
     */
    public static final class ContactDays {
        public final UUID id;
        public final String name;
        public final long days;

        ContactDays(UUID id, String name, long days) {
            this.id = id;
            this.name = name;
            this.days = days;
        }
    }

    public static final int LIST_LIMIT = 5;
    public static final int WEEKS = 8;

    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final long WEEK_MS = 7 * DAY_MS;

    public final int total;
    public final StatusCounts byStatus;

    /** Contacts "на связи": closed rings, HOT and WARM. */
    public final int inTouch;

    /** {@link #inTouch} of all contacts, 0..100; 0 when there are no contacts. */
    public final int inTouchPercent;

    public final int interactionsLastWeek;
    public final int interactionsLastMonth;

    /** Interactions per week, oldest first; the last element is the current 7 days. */
    public final List<Integer> weekly;

    /** Interactions of the last 30 days that have a channel, by channel. */
    public final Map<ChannelType, Integer> byChannelLastMonth;

    /** Interactions of the last 30 days without a channel (contact created, logged by hand). */
    public final int noChannelLastMonth;

    /**
     * "Неплохо было бы пообщаться": CHILLY contacts (time to talk, limit not over yet), closest to
     * the limit first; days = days since the last talk.
     */
    public final List<ContactDays> niceToTalk;

    public final List<ContactDays> missingLongest;

    private Statistics(Builder b) {
        total = b.total;
        byStatus = b.byStatus;
        inTouch = b.byStatus.get(ConnectionStatus.HOT) + b.byStatus.get(ConnectionStatus.WARM);
        inTouchPercent = b.total == 0 ? 0 : inTouch * 100 / b.total;
        interactionsLastWeek = b.week;
        interactionsLastMonth = b.month;
        weekly = Collections.unmodifiableList(b.weekly);
        byChannelLastMonth = Collections.unmodifiableMap(b.byChannel);
        noChannelLastMonth = b.noChannel;
        niceToTalk = Collections.unmodifiableList(b.niceToTalk);
        missingLongest = Collections.unmodifiableList(b.missing);
    }

    public static Statistics of(List<Contact> contacts, List<Interaction> interactions, long now) {
        Builder b = new Builder();
        List<Contact> contactList = contacts == null ? List.of() : contacts;
        b.total = contactList.size();
        b.byStatus = StatusCounts.of(contactList, now);
        collectContacts(b, contactList, now);
        collectInteractions(b, interactions == null ? List.of() : interactions, now);
        return new Statistics(b);
    }

    private static void collectContacts(Builder b, List<Contact> contacts, long now) {
        List<Contact> chilly = new ArrayList<>();
        for (Contact contact : contacts) {
            long left = contact.getThresholdDays() * DAY_MS - (now - contact.getLastInteraction());
            if (left <= 0) {
                b.missing.add(new ContactDays(contact.getId(), contact.getName(), -left / DAY_MS));
            } else if (contact.getConnectionStatus(now) == ConnectionStatus.CHILLY) {
                chilly.add(contact);
            }
        }
        b.missing.sort(Comparator.comparingLong((ContactDays c) -> c.days).reversed());
        b.missing = top(b.missing);
        chilly.sort(Comparator.comparingDouble((Contact c) -> -silence(c, now)));
        for (Contact contact : chilly) {
            long since = Math.max(0, (now - contact.getLastInteraction()) / DAY_MS);
            b.niceToTalk.add(new ContactDays(contact.getId(), contact.getName(), since));
        }
        b.niceToTalk = top(b.niceToTalk);
    }

    /** Days without a talk divided by the limit: closer to 1 means closer to overdue. */
    private static double silence(Contact contact, long now) {
        return (now - contact.getLastInteraction())
                / (double) (contact.getThresholdDays() * DAY_MS);
    }

    private static void collectInteractions(Builder b, List<Interaction> interactions, long now) {
        for (Interaction interaction : interactions) {
            long since = now - interaction.getTimestamp();
            if (since < 0) continue;
            if (since <= 7 * DAY_MS) b.week++;
            if (since <= 30 * DAY_MS) {
                b.month++;
                if (interaction.getChannel() == null) b.noChannel++;
                else b.byChannel.merge(interaction.getChannel(), 1, Integer::sum);
            }
            int weeksAgo = (int) (since / WEEK_MS);
            if (weeksAgo < WEEKS) {
                int index = WEEKS - 1 - weeksAgo;
                b.weekly.set(index, b.weekly.get(index) + 1);
            }
        }
    }

    /**
     * Whole percentages of {@code counts} that add up to exactly 100 (largest remainder); all zeros
     * when the total is 0.
     */
    public static int[] percentages(int[] counts) {
        int total = 0;
        for (int count : counts) total += count;
        int[] result = new int[counts.length];
        if (total == 0) return result;
        double[] remainders = new double[counts.length];
        int assigned = 0;
        for (int i = 0; i < counts.length; i++) {
            double exact = counts[i] * 100d / total;
            result[i] = (int) Math.floor(exact);
            remainders[i] = exact - result[i];
            assigned += result[i];
        }
        while (assigned < 100) {
            int best = 0;
            for (int i = 1; i < counts.length; i++) if (remainders[i] > remainders[best]) best = i;
            result[best]++;
            remainders[best] = -1;
            assigned++;
        }
        return result;
    }

    private static List<ContactDays> top(List<ContactDays> sorted) {
        return new ArrayList<>(sorted.subList(0, Math.min(LIST_LIMIT, sorted.size())));
    }

    private static final class Builder {
        int total;
        StatusCounts byStatus;
        int week;
        int month;
        int noChannel;
        final List<Integer> weekly = new ArrayList<>(Collections.nCopies(WEEKS, 0));
        final Map<ChannelType, Integer> byChannel = new EnumMap<>(ChannelType.class);
        List<ContactDays> niceToTalk = new ArrayList<>();
        List<ContactDays> missing = new ArrayList<>();
    }
}
