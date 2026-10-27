package com.example.keepthem.frontend.contact_detail;

import android.content.Context;

import androidx.annotation.StringRes;

import com.example.keepthem.R;
import com.example.keepthem.frontend.helpers.RuPlurals;

/**
 * How often the user plans to talk with a contact, in words (redesign W): "Раз в неделю" for the
 * common limits, else "Раз в 5 дней". Shown on closed rows of the list and on the contact card.
 */
public final class Rhythm {
    static final int NO_FIXED_TEXT = 0;

    private static final int DAILY = 1;
    private static final int WEEK = 7;
    private static final int TWO_WEEKS = 14;
    private static final int MONTH = 30;

    private Rhythm() {}

    public static String text(Context context, int limitDays) {
        int fixed = fixedText(limitDays);
        if (fixed != NO_FIXED_TEXT) return context.getString(fixed);
        return RuPlurals.format(context, R.array.detail_limit, limitDays);
    }

    /** Word for a common limit, or {@link #NO_FIXED_TEXT} when the day count is spelled out. */
    @StringRes
    static int fixedText(int limitDays) {
        switch (limitDays) {
            case DAILY:
                return R.string.w_rhythm_daily;
            case WEEK:
                return R.string.w_rhythm_week;
            case TWO_WEEKS:
                return R.string.w_rhythm_two_weeks;
            case MONTH:
                return R.string.w_rhythm_month;
            default:
                return NO_FIXED_TEXT;
        }
    }
}
