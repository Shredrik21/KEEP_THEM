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

    /** What to do, by the channel used last: "напиши", "позвони", "встреться". */
    @StringRes
    public static int verb(@Nullable ChannelType channel) {
        if (channel == null) return R.string.contact_hint_write;
        switch (channel) {
            case CALL:
                return R.string.contact_hint_call;
            case MEET:
                return R.string.contact_hint_meet;
            default:
                return R.string.contact_hint_write;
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
                String when = ContactTexts.daysAgo(context, daysSince);
                return lastChannelLabel == null
                        ? when
                        : context.getString(
                                R.string.contact_sub_with_channel, lastChannelLabel, when);
            case WARM:
                int left = (int) Math.max(1, daysLeft);
                return context.getResources().getQuantityString(R.plurals.days_in, left, left);
            case CHILLY:
                return context.getString(verb(lastChannel));
            default:
                int days = (int) daysSince;
                return context.getString(
                        R.string.contact_sub_with_channel,
                        context.getString(verb(lastChannel)),
                        context.getResources()
                                .getQuantityString(R.plurals.days_silence, days, days));
        }
    }

    /** Colour of the row line: status colour for CHILLY / COLD, secondary text otherwise. */
    @ColorInt
    public static int lineColor(Context context, ConnectionStatus status) {
        if (status == ConnectionStatus.CHILLY || status == ConnectionStatus.COLD) {
            return ContactTexts.textColor(context, status);
        }
        return ContextCompat.getColor(context, R.color.secondary_text);
    }
}
