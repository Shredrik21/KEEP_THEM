package com.example.keepthem.backend.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class InteractionHistoryParserTest {

    private static final long LAST = 1_700_000_000_000L;

    @Test
    public void parse_numericItemsBecomeTimestamps() {
        List<InteractionHistoryParser.Entry> entries =
                InteractionHistoryParser.parse("[\"1000\",\" 2000 \"]", LAST);

        assertEquals(2, entries.size());
        assertEquals(1000L, entries.get(0).timestamp());
        assertNull(entries.get(0).comment());
        assertEquals(2000L, entries.get(1).timestamp());
    }

    @Test
    public void parse_textItemsBecomeCommentsAtLastInteraction() {
        List<InteractionHistoryParser.Entry> entries =
                InteractionHistoryParser.parse("[\" call \",\"\",null]", LAST);

        assertEquals(1, entries.size());
        assertEquals(LAST, entries.get(0).timestamp());
        assertEquals("call", entries.get(0).comment());
    }

    @Test
    public void parse_emptyOrBrokenJsonGivesOneEntryAtLastInteraction() {
        for (String json : new String[] {null, "", "  ", "[]", "{broken", "{\"a\":1}", "null"}) {
            List<InteractionHistoryParser.Entry> entries =
                    InteractionHistoryParser.parse(json, LAST);

            assertEquals("json=" + json, 1, entries.size());
            assertEquals(LAST, entries.get(0).timestamp());
            assertNull(entries.get(0).comment());
        }
    }

    @Test
    public void parse_nonPositiveNumberIsTreatedAsComment() {
        List<InteractionHistoryParser.Entry> entries =
                InteractionHistoryParser.parse("[\"-5\"]", LAST);

        assertEquals(LAST, entries.get(0).timestamp());
        assertEquals("-5", entries.get(0).comment());
    }

    @Test
    public void parse_noHistoryAndNoLastInteractionGivesNothing() {
        assertTrue(InteractionHistoryParser.parse("[]", 0L).isEmpty());
    }
}
