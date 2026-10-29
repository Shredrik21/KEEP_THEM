package com.example.keepthem.frontend.activity_main;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.helpers.RuPlurals;

/** Words of Home (redesign W dictionary): greeting, praise, row lines, how a talk went. */
public final class HomeTexts {
    static final int MORNING_FROM = 5;
    static final int DAY_FROM = 12;
    static final int EVENING_FROM = 17;
    static final int NIGHT_FROM = 23;

    private HomeTexts() {}

    /** "Доброе утро" 5–11, "Добрый день" 12–16, "Добрый вечер" 17–22, else "Доброй ночи". */
    @StringRes
    public static int greeting(int hourOfDay) {
        if (hourOfDay >= MORNING_FROM && hourOfDay < DAY_FROM) return R.string.w_greeting_morning;
        if (hourOfDay >= DAY_FROM && hourOfDay < EVENING_FROM) return R.string.w_greeting_day;
        if (hourOfDay >= EVENING_FROM && hourOfDay < NIGHT_FROM) {
            return R.string.w_greeting_evening;
        }
        return R.string.w_greeting_night;
    }

    /** Second half of the praise: morning, day, or evening (also at night). */
    @StringRes
    public static int praiseTail(int hourOfDay) {
        if (hourOfDay >= MORNING_FROM && hourOfDay < DAY_FROM) return R.string.w_praise_morning;
        if (hourOfDay >= DAY_FROM && hourOfDay < EVENING_FROM) return R.string.w_praise_day;
        return R.string.w_praise_evening;
    }

    /** "5 разговоров за день. Отличный вечер."; null when there was no talk today. */
    @Nullable
    public static String praise(Context context, int talksToday, int hourOfDay) {
        if (talksToday <= 0) return null;
        return RuPlurals.format(context, R.array.w_talks_today, talksToday)
                + " "
                + context.getString(praiseTail(hourOfDay));
    }

    /**
     * Closed quota (texts.md 3.1): "3 из 3. Отличный вечер."; more talks than the quota keep the
     * fact "5 разговоров за день. Отличный вечер.".
     */
    public static String quotaDone(Context context, int quotaSize, int talksToday, int hourOfDay) {
        if (isOverQuota(quotaSize, talksToday)) return praise(context, talksToday, hourOfDay);
        return context.getString(
                R.string.w_quota_done_line, quotaSize, context.getString(praiseTail(hourOfDay)));
    }

    static boolean isOverQuota(int quotaSize, int talksToday) {
        return talksToday > quotaSize;
    }

    /**
     * Title of screen 2: "На сегодня всё" while others are still out of touch, else "Все на связи".
     */
    @StringRes
    public static int allGoodTitle(boolean quotaClosed, boolean othersOpen) {
        return quotaClosed && othersOpen
                ? R.string.w_quota_done_title
                : R.string.w_home_title_all_good;
    }

    /** "Давно не общались · 20 дней" (COLD) or "Общались 8 дней назад" (CHILLY). */
    public static String openLine(Context context, ConnectionStatus status, long daysSilent) {
        int forms = status == ConnectionStatus.COLD ? R.array.w_open_long : R.array.w_open_ago;
        return RuPlurals.format(context, forms, daysSilent);
    }

    /** "звонок", "Telegram", "ВКонтакте", "встреча"; empty when the talk had no channel. */
    public static String how(Context context, @Nullable ChannelType channel) {
        if (channel == null) return "";
        return context.getString(howRes(channel));
    }

    @StringRes
    static int howRes(ChannelType channel) {
        switch (channel) {
            case CALL:
                return R.string.w_how_call;
            case TELEGRAM:
                return R.string.channel_telegram;
            case VK:
                return R.string.w_how_vk;
            default:
                return R.string.w_how_meet;
        }
    }
}
