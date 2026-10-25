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
 * Time and colour helpers for contact rows and the contact screen: "4 дн. назад", same calendar
 * day, status text colour. Words of a status live in {@link StatusCopy}.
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
        return context.getResources().getQuantityString(R.plurals.days_ago, (int) days, (int) days);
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



}
