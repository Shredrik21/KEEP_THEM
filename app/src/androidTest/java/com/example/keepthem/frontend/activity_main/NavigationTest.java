package com.example.keepthem.frontend.activity_main;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.swipeLeft;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.keepthem.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Phase 4: swipe pages, menu buttons, AddContact over the pager and the Back rules. */
@RunWith(AndroidJUnit4.class)
public class NavigationTest {

    @Rule
    public ActivityScenarioRule<MainActivity> rule = new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void swipeGoesThroughAllPagesInOrder() {
        onView(withId(R.id.pager)).perform(swipeLeft());
        onView(withId(R.id.contacts_fragment_underlay)).check(matches(isCompletelyDisplayed()));
        onView(withId(R.id.pager)).perform(swipeLeft());
        onView(withText(R.string.statistics_stub_message)).check(matches(isCompletelyDisplayed()));
        onView(withId(R.id.pager)).perform(swipeLeft());
        onView(withText(R.string.settings_stub_message)).check(matches(isCompletelyDisplayed()));
    }

    @Test
    public void menuButtonOpensPageAndBackReturnsHome() {
        onView(withId(R.id.settings_button)).perform(click());
        onView(withText(R.string.settings_stub_message)).check(matches(isCompletelyDisplayed()));
        pressBack();
        onView(withId(R.id.welcome_card)).check(matches(isCompletelyDisplayed()));
    }

    @Test
    public void addContactOpensOverPagerAndBackClosesIt() {
        onView(withId(R.id.add_contact_button)).perform(click());
        onView(withId(R.id.add_contact_underlay)).check(matches(isDisplayed()));
        pressBack();
        onView(withId(R.id.welcome_card)).check(matches(isCompletelyDisplayed()));
    }
}
