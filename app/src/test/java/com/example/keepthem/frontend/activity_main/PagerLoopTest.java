package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PagerLoopTest {
    private static final int HOME = PagerLoop.START;

    @Test
    public void startIsHome() {
        assertEquals(PagerFragment.PAGE_HOME, PagerLoop.page(PagerLoop.START));
    }

    @Test
    public void page_wrapsRoundTheCircle() {
        assertEquals(PagerFragment.PAGE_SETTINGS, PagerLoop.page(HOME - 1));
        assertEquals(PagerFragment.PAGE_CONTACTS, PagerLoop.page(HOME + 1));
        assertEquals(PagerFragment.PAGE_HOME, PagerLoop.page(HOME + 4));
    }

    @Test
    public void nearest_fromHome_settingsIsOneStepBack() {
        assertEquals(HOME - 1, PagerLoop.nearest(HOME, PagerFragment.PAGE_SETTINGS));
        assertEquals(HOME + 1, PagerLoop.nearest(HOME, PagerFragment.PAGE_CONTACTS));
        assertEquals(HOME, PagerLoop.nearest(HOME, PagerFragment.PAGE_HOME));
    }

    @Test
    public void nearest_fromSettings_homeIsOneStepForward_andATieGoesForward() {
        int settings = HOME + 3;
        assertEquals(HOME + 4, PagerLoop.nearest(settings, PagerFragment.PAGE_HOME));
        assertEquals(HOME + 2, PagerLoop.nearest(HOME, PagerFragment.PAGE_STATISTICS));
    }

    @Test
    public void nearest_staysInsideThePager() {
        assertEquals(PagerLoop.START + PagerFragment.PAGE_SETTINGS, PagerLoop.nearest(0, 3));
        int last = PagerLoop.ITEM_COUNT - 1;
        assertEquals(PagerLoop.START, PagerLoop.nearest(last, PagerFragment.PAGE_HOME));
    }
}
