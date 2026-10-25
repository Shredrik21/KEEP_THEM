package com.example.keepthem.frontend.helpers;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/**
 * The one language of a status (verdict C, item 10). The UI never names HOT/WARM/CHILLY/COLD:
 *
 * <pre>
 * HOT    hot_orange    "на связи"       row: silence, only when and where you talked
 * WARM   neon_pink     "скоро"          row: "через N дней"
 * CHILLY brand_violet  "пора написать"  row: verb by channel, "напиши" / "позвони"
 * COLD   cold_blue     "давно ждут"     row: verb by channel + "N дней тишины"
 * </pre>
 */
public final class StatusCopy {

    private StatusCopy() {}

    /** Short label: statistics legend. */
    @StringRes
    public static int label(ConnectionStatus status) {
        switch (status) {
            case HOT:
                return R.string.status_label_hot;
            case WARM:
                return R.string.status_label_warm;
            case CHILLY:
                return R.string.status_label_chilly;
            default:
                return R.string.status_label_cold;
        }
    }

    /** Encouraging line on the contact screen. */
    @StringRes
    public static int mood(ConnectionStatus status) {
        switch (status) {
            case HOT:
                return R.string.detail_mood_hot;
            case WARM:
                return R.string.detail_mood_warm;
            case CHILLY:
                return R.string.detail_mood_chilly;
            default:
                return R.string.detail_mood_cold;
        }
    }


    /** Second line of a contact row, by the table above. */
    public static String rowLine(
            Context context,
            ConnectionStatus status,
            long daysLeft,
            long daysSince,
            @Nullable ChannelType lastChannel,
            @Nullable String lastChannelLabel) {
        switch (status) {
            case HOT:
                return context.getString(
                        R.string.detail_talked_ago, ContactTexts.daysAgo(context, daysSince));
            case WARM:
                return capitalizeFirst(
                        RuPlurals.format(context, R.array.days_in, Math.max(1, daysLeft)));
            default:
                return RuPlurals.format(context, R.array.days_silence, daysSince);
        }
    }

    /** First letter in upper case, for words that start a line ("Через 2 дня"). */
    public static String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    /** Colour of the row line: always secondary text; the status colour lives in the ring only. */
    @ColorInt
    public static int lineColor(Context context, ConnectionStatus status) {
        return ContextCompat.getColor(context, R.color.secondary_text);
    }
}
