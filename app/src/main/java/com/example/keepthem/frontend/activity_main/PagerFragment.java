package com.example.keepthem.frontend.activity_main;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.fragment.NavHostFragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.activity_contacts.ContactsFragment;
import com.example.keepthem.frontend.activity_statistics.StatisticsFragment;

/**
 * Start destination of nav_graph: swipeable pages Home → Contacts → Statistics under one row of
 * tabs with the settings gear (redesign W); Settings is a screen of its own. Back on any page but
 * Home returns to Home; on Home it falls through to the activity (exit).
 */
public class PagerFragment extends Fragment {
    /** Bottom system bar inset; pages are padded by it. */
    private int navBarHeight;

    public static final int PAGE_HOME = 0;
    public static final int PAGE_CONTACTS = 1;
    public static final int PAGE_STATISTICS = 2;
    private static final int PAGE_COUNT = 3;
    private static final int[] TAB_IDS = {R.id.tab_home, R.id.tab_contacts, R.id.tab_statistics};
    private static final String PREFS_FILE = "pager";
    private static final String KEY_SWIPE_HINT_SHOWN = "swipe_hint_shown";
    private static final int SWIPE_HINT_DP = 24;
    private static final long SWIPE_HINT_MS = 600L;

    private ViewPager2 pager;
    private final TextView[] tabs = new TextView[PAGE_COUNT];
    private View indicator;

    public PagerFragment() {
        super(R.layout.fragment_pager);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        pager = view.findViewById(R.id.pager);
        pager.setAdapter(new PagesAdapter(this));
        pager.setOffscreenPageLimit(PAGE_COUNT - 1);
        bindTabs(view);
        View tabBar = view.findViewById(R.id.tab_bar);
        keepTabsBelowSystemBars(tabBar);
        view.findViewById(R.id.settings_button)
                .setOnClickListener(
                        v ->
                                NavHostFragment.findNavController(this)
                                        .navigate(R.id.action_pager_to_settings));
        showSwipeHintOnce();

        OnBackPressedCallback backToHome =
                new OnBackPressedCallback(false) {
                    @Override
                    public void handleOnBackPressed() {
                        showPage(PAGE_HOME);
                    }
                };
        requireActivity()
                .getOnBackPressedDispatcher()
                .addCallback(getViewLifecycleOwner(), backToHome);
        pager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        backToHome.setEnabled(position != PAGE_HOME);
                        selectTab(position);
                    }

                    @Override
                    public void onPageScrolled(
                            int position, float positionOffset, int positionOffsetPixels) {
                        moveIndicator(position, positionOffset);
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        pager = null;
        indicator = null;
        for (int i = 0; i < PAGE_COUNT; i++) tabs[i] = null;
    }

    /** Text tabs: a tap shows the page; the indicator follows the swipe under the text. */
    private void bindTabs(View view) {
        indicator = view.findViewById(R.id.tab_indicator);
        for (int i = 0; i < PAGE_COUNT; i++) {
            int page = i;
            tabs[i] = view.findViewById(TAB_IDS[i]);
            tabs[i].setOnClickListener(v -> showPage(page));
        }
        selectTab(pager.getCurrentItem());
        tabs[0].addOnLayoutChangeListener(
                (v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
                    if (pager != null) moveIndicator(pager.getCurrentItem(), 0f);
                });
    }

    private void selectTab(int position) {
        for (int i = 0; i < PAGE_COUNT; i++) {
            if (tabs[i] != null) tabs[i].setSelected(i == position);
        }
    }

    /** Indicator between tab {@code position} and the next one, as wide as their text. */
    private void moveIndicator(int position, float offset) {
        if (indicator == null || tabs[position] == null) return;
        TextView from = tabs[position];
        TextView to = position + 1 < PAGE_COUNT ? tabs[position + 1] : from;
        float left = from.getLeft() + (to.getLeft() - from.getLeft()) * offset;
        int width = Math.round(from.getWidth() + (to.getWidth() - from.getWidth()) * offset);
        ViewGroup.LayoutParams params = indicator.getLayoutParams();
        if (params.width != width) {
            params.width = width;
            indicator.setLayoutParams(params);
        }
        indicator.setTranslationX(left);
    }

    /**
     * The tab row floats over the pages: it is padded by the status bar and cutout, and every page
     * is padded by the tabs' height on top and the navigation bar at the bottom.
     */
    private void keepTabsBelowSystemBars(View tabs) {
        ViewCompat.setOnApplyWindowInsetsListener(
                tabs,
                (v, insets) -> {
                    Insets bars =
                            insets.getInsets(
                                    WindowInsetsCompat.Type.systemBars()
                                            | WindowInsetsCompat.Type.displayCutout());
                    v.setPadding(bars.left, bars.top, bars.right, 0);
                    if (navBarHeight != bars.bottom) {
                        navBarHeight = bars.bottom;
                        offsetPages(v.getHeight());
                    }
                    return insets;
                });
        ViewCompat.requestApplyInsets(tabs);
        tabs.addOnLayoutChangeListener(
                (v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
                    if (b - t != oldB - oldT) offsetPages(b - t);
                });
        getChildFragmentManager()
                .registerFragmentLifecycleCallbacks(
                        new FragmentManager.FragmentLifecycleCallbacks() {
                            @Override
                            public void onFragmentViewCreated(
                                    @NonNull FragmentManager fm,
                                    @NonNull Fragment f,
                                    @NonNull View v,
                                    @Nullable Bundle state) {
                                offsetPage(v, tabs.getHeight());
                            }
                        },
                        false);
    }

    private void offsetPages(int tabsHeight) {
        for (Fragment page : getChildFragmentManager().getFragments()) {
            if (page.getView() != null) offsetPage(page.getView(), tabsHeight);
        }
    }

    /** Pages sit below the tabs and above the navigation bar (edge-to-edge). */
    private void offsetPage(View root, int tabsHeight) {
        Object original = root.getTag(R.id.pager);
        if (original == null) {
            original = root.getPaddingTop();
            root.setTag(R.id.pager, original);
        }
        root.setPadding(
                root.getPaddingLeft(),
                (int) original + tabsHeight,
                root.getPaddingRight(),
                navBarHeight);
    }

    /**
     * First launch only: nudges the pager 24dp toward the next page and back, so swiping is
     * discoverable.
     */
    private void showSwipeHintOnce() {
        SharedPreferences prefs =
                requireContext().getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_SWIPE_HINT_SHOWN, false)) return;
        prefs.edit().putBoolean(KEY_SWIPE_HINT_SHOWN, true).apply();

        float distance = SWIPE_HINT_DP * getResources().getDisplayMetrics().density;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, distance, 0f);
        animator.setDuration(SWIPE_HINT_MS);
        float[] dragged = {0f};
        animator.addUpdateListener(
                a -> {
                    if (pager == null || !pager.isFakeDragging()) return;
                    float offset = (float) a.getAnimatedValue();
                    pager.fakeDragBy(dragged[0] - offset);
                    dragged[0] = offset;
                });
        animator.addListener(
                new android.animation.AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(android.animation.Animator animation) {
                        if (pager != null && pager.isFakeDragging()) pager.endFakeDrag();
                    }
                });
        pager.post(
                () -> {
                    if (pager != null && pager.beginFakeDrag()) animator.start();
                });
    }

    public void showPage(int page) {
        if (pager != null) pager.setCurrentItem(page);
    }

    /** Contacts page filtered by a status (null = all), e.g. from a statistics legend row. */
    public void showContacts(@Nullable ConnectionStatus status) {
        showPage(PAGE_CONTACTS);
        // FragmentStateAdapter tags its pages "f" + item id (= position here).
        Fragment page = getChildFragmentManager().findFragmentByTag("f" + PAGE_CONTACTS);
        if (page instanceof ContactsFragment) ((ContactsFragment) page).showStatus(status);
    }

    private static final class PagesAdapter extends FragmentStateAdapter {
        PagesAdapter(Fragment host) {
            super(host);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case PAGE_CONTACTS:
                    return new ContactsFragment();
                case PAGE_STATISTICS:
                    return new StatisticsFragment();
                default:
                    return new HomeFragment();
            }
        }

        @Override
        public int getItemCount() {
            return PAGE_COUNT;
        }
    }
}
