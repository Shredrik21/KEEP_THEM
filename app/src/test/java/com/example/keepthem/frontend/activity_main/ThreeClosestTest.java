package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class ThreeClosestTest {

    @Test
    public void add_keepsAtMostThreeTrimmedUniqueNames() {
        ThreeClosest picked = new ThreeClosest();

        assertTrue(picked.add(" Мама "));
        assertFalse(picked.add("мама"));
        assertFalse(picked.add("   "));
        assertTrue(picked.add("Костя"));
        assertTrue(picked.add("Лена"));
        assertFalse(picked.add("Саша"));

        assertTrue(picked.isFull());
        assertEquals(List.of("Мама", "Костя", "Лена"), picked.names());
    }

    @Test
    public void remove_freesAPlace() {
        ThreeClosest picked = new ThreeClosest();
        picked.add("A1");
        picked.add("B2");
        picked.add("C3");

        picked.remove("B2");

        assertFalse(picked.isFull());
        assertEquals(List.of("A1", "C3"), picked.names());
    }
}
