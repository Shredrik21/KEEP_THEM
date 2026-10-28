package com.example.keepthem.backend.contact.domain;

public final class ContactRules {
    private ContactRules() {}

    public static final int NAME_MAX_LENGTH = 100;
    public static final int NAME_MIN_LENGTH = 2;
    public static final int THRESHOLD_DAYS_MIN = 1;
    public static final int THRESHOLD_DAYS_MAX = 365;

    /** HOT lasts a third of the limit, in whole days, but at least 1 and at most 7 (Designer). */
    public static final int HOT_MIN_DAYS = 1;

    public static final int HOT_MAX_DAYS = 7;
    private static final double HOT_SHARE = 1d / 3d;

    /** Days a contact stays HOT after a talk: 5-day limit → 2, a month → 7, one day → 1. */
    public static int hotDays(int thresholdDays) {
        long third = Math.round(thresholdDays * HOT_SHARE);
        return (int) Math.max(HOT_MIN_DAYS, Math.min(HOT_MAX_DAYS, third));
    }
}
