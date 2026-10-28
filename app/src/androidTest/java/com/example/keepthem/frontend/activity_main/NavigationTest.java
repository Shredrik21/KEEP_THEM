package com.example.keepthem.frontend.activity_main;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.swipeLeft;
import static androidx.test.espresso.action.ViewActions.swipeRight;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import android.os.SystemClock;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.viewpager2.widget.ViewPager2;

import com.example.keepthem.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * The circle Home → Contacts → Statistics → Settings → Home, the settings gear, AddContact over the
 * pager and Back.
 */
@RunWith(AndroidJUnit4.class)
public class NavigationTest {
    private static final long SHEET_EXIT_TIMEOUT_MS = 2000L;
    private static final long POLL_MS = 50L;

    @Rule
    public ActivityScenarioRule<MainActivity> rule = new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void swipeLeftGoesRoundTheWholeCircle() {
        onView(withId(R.id.pager)).perform(swipeLeft());
        onView(withId(R.id.contacts_fragment_underlay)).check(matches(isDisplayed()));
        onView(withId(R.id.pager)).perform(swipeLeft());
        onView(withId(R.id.stats_in_touch_percent)).check(matches(isDisplayed()));
        onView(withId(R.id.pager)).perform(swipeLeft());
        onView(withId(R.id.settings_default_limit)).check(matches(isDisplayed()));
        onView(withId(R.id.pager)).perform(swipeLeft());
        onView(withId(R.id.welcome_card)).check(matches(isCompletelyDisplayed()));
    }

    @Test
    public void swipeRightFromHomeOpensSettings() {
        onView(withId(R.id.pager)).perform(swipeRight());
        onView(withId(R.id.settings_default_limit)).check(matches(isDisplayed()));
    }

    @Test
    public void settingsGearOpensSettingsAndBackReturnsHome() {
        onView(withId(R.id.settings_button)).perform(click());
        onView(withId(R.id.settings_default_limit)).check(matches(isDisplayed()));
        pressBack();
        onView(withId(R.id.welcome_card)).check(matches(isCompletelyDisplayed()));
    }

    @Test
    public void addContactOpensOverPagerAndBackClosesIt() {
        // Jump without a smooth scroll: with animations on, the FAB is still sliding in after a
        // swipe.
        rule.getScenario()
                .onActivity(
                        activity ->
                                ((ViewPager2) activity.findViewById(R.id.pager))
                                        .setCurrentItem(
                                                PagerLoop.START + PagerFragment.PAGE_CONTACTS,
                                                false));
        onView(withId(R.id.contacts_add_contact_button)).perform(click());
        onView(withId(R.id.add_contact_underlay)).check(matches(isDisplayed()));
        pressBack();
        waitUntilGone(R.id.add_contact_underlay);
        onView(withId(R.id.pager)).check(matches(isDisplayed()));
    }

    /** The bottom sheet slides out after Back, and Espresso does not wait for that animation. */
    private static void waitUntilGone(int viewId) {
        long deadline = SystemClock.uptimeMillis() + SHEET_EXIT_TIMEOUT_MS;
        while (true) {
            try {
                onView(withId(viewId)).check(doesNotExist());
                return;
            } catch (AssertionError stillShown) {
                if (SystemClock.uptimeMillis() > deadline) throw stillShown;
                SystemClock.sleep(POLL_MS);
            }
        }
    }
}
