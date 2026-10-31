package com.example.keepthem.frontend.activity_contacts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Cells of the "Пора пообщаться" ring grid: all people up to eight, else seven and "ещё N". */
public class RingGridAdapterTest {

    private static List<ContactListItem> people(int count) {
        List<ContactListItem> people = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            people.add(
                    new ContactListItem(
                            UUID.randomUUID(),
                            "Человек " + i,
                            ConnectionStatus.COLD,
                            0,
                            7,
                            0,
                            null,
                            i,
                            false,
                            0d,
                            null));
        }
        return people;
    }

    @Test
    public void eightPeople_allShownWithoutMore() {
        List<ContactListItem> eight = people(8);

        List<RingGridAdapter.Cell> cells = RingGridAdapter.cells(eight, false);

        assertEquals(8, cells.size());
        assertEquals(eight.get(7), cells.get(7).person());
    }

    @Test
    public void ninePeople_sevenInUrgencyOrderAndMoreTwo() {
        List<ContactListItem> nine = people(9);

        List<RingGridAdapter.Cell> cells = RingGridAdapter.cells(nine, false);

        assertEquals(RingGridAdapter.MAX_CELLS, cells.size());
        assertEquals(nine.get(0), cells.get(0).person());
        assertEquals(nine.get(6), cells.get(6).person());
        assertNull(cells.get(7).person());
        assertEquals(2, cells.get(7).more());
    }

    @Test
    public void expanded_showsEveryone() {
        List<RingGridAdapter.Cell> cells = RingGridAdapter.cells(people(27), true);

        assertEquals(27, cells.size());
    }

    @Test
    public void nobody_noCells() {
        assertEquals(0, RingGridAdapter.cells(List.of(), false).size());
    }
}
