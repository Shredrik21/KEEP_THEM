package com.example.keepthem.frontend.helpers;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

import java.util.Calendar;

/**
 * Words the contact list and the contact screen show instead of status names: "4 дн. назад",
 * "позвони", "Пора напомнить о себе". The UI shows status by colour only (design canvas).
 */
public final class ContactTexts {

    private ContactTexts() {}

    /** Both times fall on the same calendar day in the device time zone. */
    public static boolean isSameDay(long a, long b) {
        Calendar first = Calendar.getInstance();
        first.setTimeInMillis(a);
        Calendar second = Calendar.getInstance();
        second.setTimeInMillis(b);
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR)
                && first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR);
    }

    /** "сегодня", "вчера" or "N дн. назад". */
    public static String daysAgo(Context context, long days) {
        if (days <= 0) return context.getString(R.string.time_today);
        if (days == 1) return context.getString(R.string.time_yesterday);
        return context.getString(R.string.time_days_ago, (int) days);
    }

    /** Text colour for a status: the scale colour, CHILLY lightened for contrast on dark. */
    @ColorInt
    public static int textColor(Context context, ConnectionStatus status) {
        int res =
                status == ConnectionStatus.CHILLY
                        ? R.color.brand_violet_text
                        : ConnectionStatusColorHelper.of(status);
        return ContextCompat.getColor(context, res);
    }

    /** What to do with someone who is waiting, by the last channel: "позвони", "напиши". */
    @StringRes
    public static int actionHint(@Nullable ChannelType lastChannel) {
        if (lastChannel == null) return R.string.contact_hint_any;
        switch (lastChannel) {
            case CALL:
                return R.string.contact_hint_call;
            case MEET:
                return R.string.contact_hint_meet;
            default:
                return R.string.contact_hint_write;
        }
    }

    /** Statistics legend label for a status, in words of the app, not status names. */
    @StringRes
    public static int legend(ConnectionStatus status) {
        switch (status) {
            case HOT:
                return R.string.legend_hot;
            case WARM:
                return R.string.legend_warm;
            case CHILLY:
                return R.string.legend_chilly;
            default:
                return R.string.legend_cold;
        }
    }

    /** Encouraging line on the contact screen for a status. */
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
}
