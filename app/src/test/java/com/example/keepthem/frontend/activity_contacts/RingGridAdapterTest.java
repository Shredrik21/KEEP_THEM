package com.example.keepthem.frontend.activity_contacts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Cells of the "Пора пообщаться" row: up to four people, else three and "ещё N"; opened, all and "Свернуть". */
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
    public void fourPeople_oneRowWithoutMore() {
        List<ContactListItem> four = people(4);

        List<RingGridAdapter.Cell> cells = RingGridAdapter.cells(four, false);

        assertEquals(4, cells.size());
        assertEquals(four.get(3), cells.get(3).person());
    }

    @Test
    public void ninePeople_threeInUrgencyOrderAndMoreSix() {
        List<ContactListItem> nine = people(9);

        List<RingGridAdapter.Cell> cells = RingGridAdapter.cells(nine, false);

        assertEquals(RingGridAdapter.MAX_CELLS, cells.size());
        assertEquals(nine.get(0), cells.get(0).person());
        assertEquals(nine.get(2), cells.get(2).person());
        assertNull(cells.get(3).person());
        assertEquals(6, cells.get(3).more());
    }

    @Test
    public void expanded_showsEveryoneAndCollapse() {
        List<RingGridAdapter.Cell> cells = RingGridAdapter.cells(people(27), true);

        assertEquals(28, cells.size());
        assertNull(cells.get(27).person());
        assertEquals(RingGridAdapter.COLLAPSE, cells.get(27).more());
    }

    @Test
    public void expandedFour_noCollapse() {
        assertEquals(4, RingGridAdapter.cells(people(4), true).size());
    }

    @Test
    public void nobody_noCells() {
        assertEquals(0, RingGridAdapter.cells(List.of(), false).size());
    }
}
