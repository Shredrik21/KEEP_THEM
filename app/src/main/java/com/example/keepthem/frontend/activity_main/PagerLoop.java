package com.example.keepthem.frontend.activity_main;

/**
 * Endless circle of pages Home → Contacts → Statistics → Settings → Home: the pager has {@link
 * #ITEM_COUNT} items, item {@code i} shows page {@code i % pages}, and the pager starts in the
 * middle, so a swipe right from Home shows Settings and a swipe left from Settings shows Home.
 */
final class PagerLoop {
    static final int PAGES = 4;

    /** Rounds of the circle on each side of the start; far more than anyone swipes. */
    private static final int ROUNDS = 1000;

    static final int ITEM_COUNT = PAGES * 2 * ROUNDS;
    static final int START = PAGES * ROUNDS;

    private PagerLoop() {}

    /** Page shown by pager item {@code position}. */
    static int page(int position) {
        return Math.floorMod(position, PAGES);
    }

    /** Pager item of {@code page} closest to {@code current}; a tie goes forward. */
    static int nearest(int current, int page) {
        int delta = Math.floorMod(page - page(current), PAGES);
        if (delta > PAGES / 2) delta -= PAGES;
        int target = current + delta;
        if (target < 0 || target >= ITEM_COUNT) return START + page;
        return target;
    }
}
