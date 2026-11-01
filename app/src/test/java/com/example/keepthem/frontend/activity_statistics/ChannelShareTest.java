package com.example.keepthem.frontend.activity_statistics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.channel.domain.ChannelType;

import org.junit.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ChannelShareTest {

    private static Map<ChannelType, Integer> counts(Object... pairs) {
        Map<ChannelType, Integer> map = new EnumMap<>(ChannelType.class);
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((ChannelType) pairs[i], (Integer) pairs[i + 1]);
        }
        return map;
    }

    @Test
    public void rows_areSortedByCountAndSkipZeros() {
        List<ChannelShare.Row> rows =
                ChannelShare.rows(
                        counts(ChannelType.CALL, 2, ChannelType.MEET, 5, ChannelType.VK, 0));

        assertEquals(2, rows.size());
        assertEquals(ChannelType.MEET, rows.get(0).type);
        assertEquals(5, rows.get(0).count);
        assertEquals(ChannelType.CALL, rows.get(1).type);
    }

    @Test
    public void rows_areEmptyWithoutChannels() {
        assertTrue(ChannelShare.rows(counts()).isEmpty());
        assertTrue(ChannelShare.rows(null).isEmpty());
    }

    @Test
    public void favourite_isTheSingleLeaderAmongSeveralChannels() {
        assertEquals(
                ChannelType.TELEGRAM,
                ChannelShare.favourite(
                        ChannelShare.rows(counts(ChannelType.TELEGRAM, 4, ChannelType.CALL, 1))));
    }

    @Test
    public void favourite_isNullForOneChannelOrATie() {
        assertNull(ChannelShare.favourite(ChannelShare.rows(counts(ChannelType.MEET, 1))));
        assertNull(
                ChannelShare.favourite(
                        ChannelShare.rows(counts(ChannelType.MEET, 2, ChannelType.CALL, 2))));
        assertNull(ChannelShare.favourite(ChannelShare.rows(counts())));
    }

    @Test
    public void scaleMax_isTheLargestRowIncludingUnknown() {
        List<ChannelShare.Row> rows = ChannelShare.rows(counts(ChannelType.MEET, 1));

        assertEquals(23, ChannelShare.scaleMax(rows, 23));
        assertEquals(1, ChannelShare.scaleMax(rows, 0));
        assertEquals(4, ChannelShare.scaleMax(ChannelShare.rows(counts()), 4));
        assertEquals(1, ChannelShare.scaleMax(ChannelShare.rows(counts()), 0));
    }
}
