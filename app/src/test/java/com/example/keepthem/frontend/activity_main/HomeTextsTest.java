package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;

import org.junit.Test;

public class HomeTextsTest {

    @Test
    public void greeting_followsTheHour() {
        assertEquals(R.string.w_greeting_night, HomeTexts.greeting(4));
        assertEquals(R.string.w_greeting_morning, HomeTexts.greeting(5));
        assertEquals(R.string.w_greeting_morning, HomeTexts.greeting(11));
        assertEquals(R.string.w_greeting_day, HomeTexts.greeting(12));
        assertEquals(R.string.w_greeting_evening, HomeTexts.greeting(17));
        assertEquals(R.string.w_greeting_evening, HomeTexts.greeting(22));
        assertEquals(R.string.w_greeting_night, HomeTexts.greeting(23));
    }

    @Test
    public void praiseTail_isEveningAtNight() {
        assertEquals(R.string.w_praise_morning, HomeTexts.praiseTail(9));
        assertEquals(R.string.w_praise_day, HomeTexts.praiseTail(14));
        assertEquals(R.string.w_praise_evening, HomeTexts.praiseTail(20));
        assertEquals(R.string.w_praise_evening, HomeTexts.praiseTail(1));
    }

    @Test
    public void allGoodTitle_isQuotaDoneOnlyWhileOthersAreOutOfTouch() {
        assertEquals(R.string.w_quota_done_title, HomeTexts.allGoodTitle(true, true));
        assertEquals(R.string.w_home_title_all_good, HomeTexts.allGoodTitle(true, false));
        assertEquals(R.string.w_home_title_all_good, HomeTexts.allGoodTitle(false, false));
    }

    @Test
    public void quotaDone_keepsTheTalkCountOnlyAboveTheQuota() {
        assertFalse(HomeTexts.isOverQuota(3, 3));
        assertFalse(HomeTexts.isOverQuota(1, 1));
        assertTrue(HomeTexts.isOverQuota(3, 5));
    }

    @Test
    public void howRes_namesEveryChannel() {
        assertEquals(R.string.w_how_call, HomeTexts.howRes(ChannelType.CALL));
        assertEquals(R.string.channel_telegram, HomeTexts.howRes(ChannelType.TELEGRAM));
        assertEquals(R.string.w_how_vk, HomeTexts.howRes(ChannelType.VK));
        assertEquals(R.string.w_how_meet, HomeTexts.howRes(ChannelType.MEET));
    }

    @Test
    public void dayBar_isOneSegmentPerTalkUpToSeven_thenOneBar() {
        assertEquals(0, DayProgressView.segments(0));
        assertEquals(5, DayProgressView.segments(5));
        assertEquals(7, DayProgressView.segments(7));
        assertEquals(1, DayProgressView.segments(8));
    }
}
