package com.example.keepthem.frontend.helpers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.note.domain.Note;

import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The reminder Home and Contacts show per person: overdue/today first, else the nearest one. */
public class ReminderPickTest {
    private static final long END_OF_TODAY = 1_000_000L;
    private static final UUID ANYA = UUID.randomUUID();
    private static final UUID KOSTYA = UUID.randomUUID();

    private static Note note(UUID contact, String title, long when) {
        return new Note(UUID.randomUUID(), contact, title, "", when);
    }

    @Test
    public void overdueBeforeTodayAndFuture_overdueShownWithTwoMore() {
        Note future = note(ANYA, "Билеты", END_OF_TODAY + 5);
        Note overdue = note(ANYA, "Поздравить", END_OF_TODAY - 500);
        Note today = note(ANYA, "Позвонить", END_OF_TODAY - 10);

        ReminderPick.Reminder picked =
                ReminderPick.byContact(List.of(future, overdue, today)).get(ANYA);

        assertEquals(overdue, picked.note());
        assertEquals(2, picked.more());
        assertTrue(picked.isDue(END_OF_TODAY));
    }

    @Test
    public void onlyFuture_nearestShownAndNotDue() {
        Note later = note(KOSTYA, "Вернуть книгу", END_OF_TODAY + 900);
        Note nearest = note(KOSTYA, "Встреча", END_OF_TODAY + 100);

        ReminderPick.Reminder picked = ReminderPick.byContact(List.of(later, nearest)).get(KOSTYA);

        assertEquals(nearest, picked.note());
        assertEquals(1, picked.more());
        assertFalse(picked.isDue(END_OF_TODAY));
    }

    @Test
    public void notesWithoutReminder_noReminder() {
        Map<UUID, ReminderPick.Reminder> picked =
                ReminderPick.byContact(List.of(note(ANYA, "Просто заметка", 0)));

        assertTrue(picked.isEmpty());
    }

    @Test
    public void peopleKeptApart() {
        Map<UUID, ReminderPick.Reminder> picked =
                ReminderPick.byContact(
                        List.of(note(ANYA, "А", END_OF_TODAY), note(KOSTYA, "К", END_OF_TODAY)));

        assertEquals(0, picked.get(ANYA).more());
        assertEquals(0, picked.get(KOSTYA).more());
    }
}
