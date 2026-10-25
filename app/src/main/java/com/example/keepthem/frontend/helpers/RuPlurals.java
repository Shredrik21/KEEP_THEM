package com.example.keepthem.frontend.helpers;

import android.content.Context;

import androidx.annotation.ArrayRes;

/**
 * Russian plural forms chosen by our own rule, so "19 дней" stays right on a phone set to English
 * (Android picks plurals by the device language, which gave "19 дня"). Resources are string
 * arrays of three forms: one ("1 день"), few ("2 дня"), many ("5 дней").
 */
public final class RuPlurals {

    private RuPlurals() {}

    /** 0 for 1, 21, 31...; 1 for 2–4, 22–24...; 2 for 0, 5–20, 25–30... */
    public static int formIndex(long n) {
        long abs = Math.abs(n);
        long lastTwo = abs % 100;
        long last = abs % 10;
        if (lastTwo >= 11 && lastTwo <= 14) return 2;
        if (last == 1) return 0;
        if (last >= 2 && last <= 4) return 1;
        return 2;
    }

    /** The form of {@code n} with {@code n} put into its %1$d. */
    public static String format(Context context, @ArrayRes int forms, long n) {
        return String.format(word(context, forms, n), n);
    }

    /** The form of {@code n} as is, for forms without a number ("день" / "дня" / "дней"). */
    public static String word(Context context, @ArrayRes int forms, long n) {
        return context.getResources().getStringArray(forms)[formIndex(n)];
    }
}
