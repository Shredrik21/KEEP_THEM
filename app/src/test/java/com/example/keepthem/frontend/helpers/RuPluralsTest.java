package com.example.keepthem.frontend.helpers;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RuPluralsTest {

    @Test
    public void formIndex_followsRussianRules() {
        assertEquals(0, RuPlurals.formIndex(1));
        assertEquals(0, RuPlurals.formIndex(21));
        assertEquals(1, RuPlurals.formIndex(2));
        assertEquals(1, RuPlurals.formIndex(24));
        assertEquals(2, RuPlurals.formIndex(5));
        assertEquals(2, RuPlurals.formIndex(11));
        assertEquals(2, RuPlurals.formIndex(14));
        assertEquals(2, RuPlurals.formIndex(19));
        assertEquals(2, RuPlurals.formIndex(0));
        assertEquals(0, RuPlurals.formIndex(101));
        assertEquals(2, RuPlurals.formIndex(112));
    }
}
