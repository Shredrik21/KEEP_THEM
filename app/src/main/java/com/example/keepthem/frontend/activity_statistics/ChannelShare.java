package com.example.keepthem.frontend.activity_statistics;

import androidx.annotation.Nullable;

import com.example.keepthem.backend.channel.domain.ChannelType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * "Как общались за месяц": channels of the last 30 days, most used first, and the favourite one for
 * the headline. Talks without a channel are left out: most of them are contact creations.
 */
public final class ChannelShare {
    private ChannelShare() {}

    /** One channel and how many talks went through it. */
    public static final class Row {
        public final ChannelType type;
        public final int count;

        Row(ChannelType type, int count) {
            this.type = type;
            this.count = count;
        }
    }

    /** Channels with at least one talk, most used first (ties keep the enum order). */
    public static List<Row> rows(@Nullable Map<ChannelType, Integer> byChannel) {
        if (byChannel == null) return List.of();
        List<Row> rows = new ArrayList<>();
        for (ChannelType type : ChannelType.values()) {
            Integer count = byChannel.get(type);
            if (count != null && count > 0) rows.add(new Row(type, count));
        }
        rows.sort(Comparator.comparingInt((Row r) -> r.count).reversed());
        return Collections.unmodifiableList(rows);
    }

    /** "Чаще всего — …": the leader among two or more channels; null for one channel or a tie. */
    @Nullable
    public static ChannelType favourite(List<Row> rows) {
        if (rows.size() < 2 || rows.get(0).count == rows.get(1).count) return null;
        return rows.get(0).type;
    }

    /**
     * The count every bar is scaled to: the most used channel or the "Неизвестно" row (talks
     * without a channel), whichever is larger; at least 1.
     */
    public static int scaleMax(List<Row> rows, int unknown) {
        int top = rows.isEmpty() ? 0 : rows.get(0).count;
        return Math.max(1, Math.max(top, unknown));
    }
}
