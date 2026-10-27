package com.example.keepthem.frontend.activity_contacts;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The two sections of the W contacts list (spec, screen 3): "Пора пообщаться" holds open rings
 * (CHILLY, COLD) in the order they come (most urgent first), "На связи" holds closed rings (HOT,
 * WARM) with the freshest talk on top. A search query filters both, ignoring case and ё/е.
 */
final class ContactSections {
    private static final Locale RU = new Locale("ru");

    final List<ContactListItem> open;
    final List<ContactListItem> closed;

    private ContactSections(List<ContactListItem> open, List<ContactListItem> closed) {
        this.open = List.copyOf(open);
        this.closed = List.copyOf(closed);
    }

    static ContactSections of(List<ContactListItem> items, @Nullable String query) {
        List<ContactListItem> open = new ArrayList<>();
        List<ContactListItem> closed = new ArrayList<>();
        for (ContactListItem item : items) {
            if (!matches(item.getName(), query)) continue;
            (item.isWaiting() ? open : closed).add(item);
        }
        closed.sort(
                Comparator.comparingLong(ContactListItem::getLastInteraction)
                        .reversed()
                        .thenComparing(ContactListItem::getName, String.CASE_INSENSITIVE_ORDER));
        return new ContactSections(open, closed);
    }

    boolean isEmpty() {
        return open.isEmpty() && closed.isEmpty();
    }

    /** A blank query matches everyone; otherwise a substring match without case and ё/е. */
    static boolean matches(@Nullable String name, @Nullable String query) {
        String needle = normalize(query);
        if (needle.isEmpty()) return true;
        return normalize(name).contains(needle);
    }

    private static String normalize(@Nullable String text) {
        if (text == null) return "";
        return text.trim().toLowerCase(RU).replace('ё', 'е');
    }
}
