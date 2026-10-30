package com.example.keepthem.frontend.activity_main;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.activity_contacts.ContactsFragment;
import com.example.keepthem.frontend.activity_settings.SettingsFragment;
import com.example.keepthem.frontend.activity_statistics.StatisticsFragment;

/**
 * Start destination of nav_graph: an endless circle of swipeable pages Home → Contacts → Statistics
 * → Settings → Home ({@link PagerLoop}) under one row of three tabs and the settings gear (redesign
 * W). A swipe right from Home shows Settings. Back on any page but Home returns to Home; on Home it
 * falls through to the activity (exit).
 */
public class PagerFragment extends Fragment {
    /** Bottom system bar inset; pages are padded by it. */
    private int navBarHeight;

    public static final int PAGE_HOME = 0;
    public static final int PAGE_CONTACTS = 1;
    public static final int PAGE_STATISTICS = 2;
    public static final int PAGE_SETTINGS = 3;
    private static final int TAB_COUNT = 3;
    private static final int[] TAB_IDS = {R.id.tab_home, R.id.tab_contacts, R.id.tab_statistics};
    private static final String PREFS_FILE = "pager";
    private static final String KEY_SWIPE_HINT_SHOWN = "swipe_hint_shown";
    private static final int SWIPE_HINT_DP = 24;
    private static final long SWIPE_HINT_MS = 600L;
    private static final float GEAR_TURN_DEGREES = 90f;
    private static final long GEAR_TURN_MS = 450L;
    private static final long FADE_OUT_MS = 90L;
    private static final long FADE_IN_MS = 220L;
    private static final float FADE_IN_SCALE = 0.97f;

    private ViewPager2 pager;
    private final TextView[] tabs = new TextView[TAB_COUNT];
    private View indicator;
    private ImageButton gear;

    /** A tap's fade-through is running: the indicator glides on its own, not with the scroll. */
    private boolean fading;

    @Nullable private ValueAnimator indicatorGlide;

    /**
     * Pager item shown last. The fragment outlives its view while a contact screen is on top, and
     * the view comes back without a saved state: the pager returns to this item, not to Home.
     */
    private int lastItem = PagerLoop.START;

    public PagerFragment() {
        super(R.layout.fragment_pager);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        pager = view.findViewById(R.id.pager);
        pager.setAdapter(new PagesAdapter(this));
        // Neighbours only: further items of the circle are other copies of the same pages.
        pager.setOffscreenPageLimit(1);
        if (savedInstanceState == null) pager.setCurrentItem(lastItem, false);
        gear = view.findViewById(R.id.settings_button);
        gear.setOnClickListener(v -> showPage(PAGE_SETTINGS));
        bindTabs(view);
        View tabBar = view.findViewById(R.id.tab_bar);
        keepTabsBelowSystemBars(tabBar);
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
                        lastItem = position;
                        int page = PagerLoop.page(position);
                        backToHome.setEnabled(page != PAGE_HOME);
                        selectTab(page);
                    }

                    @Override
                    public void onPageScrolled(
                            int position, float positionOffset, int positionOffsetPixels) {
                        if (!fading) moveIndicator(PagerLoop.page(position), positionOffset);
                    }
                });
    }

    /**
     * The pager restores its item without onPageSelected; the tabs and the indicator follow it here
     * (posted: a size change inside a layout pass would be dropped).
     */
    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        syncTabs();
    }

    private void syncTabs() {
        if (pager == null) return;
        pager.post(
                () -> {
                    if (pager == null) return;
                    lastItem = pager.getCurrentItem();
                    selectTab(currentPage());
                    moveIndicator(currentPage(), 0f);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (indicatorGlide != null) indicatorGlide.cancel();
        indicatorGlide = null;
        if (pager != null) pager.animate().cancel();
        fading = false;
        pager = null;
        indicator = null;
        gear = null;
        for (int i = 0; i < TAB_COUNT; i++) tabs[i] = null;
    }

    /** Text tabs: a tap shows the page; the indicator follows the swipe under the text. */
    private void bindTabs(View view) {
        indicator = view.findViewById(R.id.tab_indicator);
        for (int i = 0; i < TAB_COUNT; i++) {
            int page = i;
            tabs[i] = view.findViewById(TAB_IDS[i]);
            tabs[i].setOnClickListener(v -> showPage(page));
        }
        selectTab(currentPage());
        // Tab widths are known only after layout; resizing the indicator inside the same layout
        // pass is dropped, which left Home without its indicator at start.
        tabs[0].addOnLayoutChangeListener(
                (v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
                    if (r - l != oldR - oldL || l != oldL) syncTabs();
                });
    }

    /**
     * Settings has no tab: then no tab is selected and the gear is stroked with the scale gradient
     * ({@code ic_settings_gradient}); elsewhere it is the plain outline in secondary_text.
     */
    private void selectTab(int page) {
        for (int i = 0; i < TAB_COUNT; i++) {
            if (tabs[i] != null) tabs[i].setSelected(i == page);
        }
        if (gear == null) return;
        boolean settings = page == PAGE_SETTINGS;
        boolean shown = gear.getDrawable() != null;
        if (gear.isSelected() == settings && shown) return;
        gear.setSelected(settings);
        if (settings && shown) {
            // Arriving at Settings turns the cog a quarter, like a gear catching (item 1.2).
            gear.animate()
                    .rotationBy(GEAR_TURN_DEGREES)
                    .setDuration(GEAR_TURN_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
        gear.setImageResource(settings ? R.drawable.ic_settings_gradient : R.drawable.ic_settings);
        gear.setImageTintList(
                settings
                        ? null
                        : ColorStateList.valueOf(
                                ContextCompat.getColor(requireContext(), R.color.secondary_text)));
    }

    /**
     * Indicator between {@code page} and the next one round the circle: as wide as a tab's text; it
     * slides toward the gear while fading out, since Settings is marked by the gradient gear.
     */
    private void moveIndicator(int page, float offset) {
        if (indicator == null || tabs[0] == null || gear == null) return;
        int next = PagerLoop.page(page + 1);
        float fromLeft = targetLeft(page);
        float toLeft = targetLeft(next);
        float fromWidth = targetWidth(page);
        float toWidth = targetWidth(next);
        int width = Math.round(fromWidth + (toWidth - fromWidth) * offset);
        ViewGroup.LayoutParams params = indicator.getLayoutParams();
        if (params.width != width) {
            params.width = width;
            indicator.setLayoutParams(params);
        }
        indicator.setTranslationX(fromLeft + (toLeft - fromLeft) * offset);
        // Settings has no line: it fades out on the way to the gear and back in on the way out.
        float alpha = 1f;
        if (page == PAGE_STATISTICS) alpha = 1f - offset;
        if (page == PAGE_SETTINGS) alpha = offset;
        indicator.setAlpha(alpha);
    }

    /** Left edge of a page's mark, in the coordinates of the tab texts (the indicator's start). */
    private float targetLeft(int page) {
        if (page != PAGE_SETTINGS) return tabs[page].getLeft();
        View tabsFrame = (View) tabs[0].getParent().getParent();
        float gearInFrame = gear.getLeft() - tabsFrame.getLeft() - tabsFrame.getPaddingLeft();
        return gearInFrame + (gear.getWidth() - targetWidth(PAGE_SETTINGS)) / 2f;
    }

    private float targetWidth(int page) {
        if (page != PAGE_SETTINGS) return tabs[page].getWidth();
        return gear.getDrawable() == null ? 0 : gear.getDrawable().getIntrinsicWidth();
    }

    private int currentPage() {
        return pager == null ? PAGE_HOME : PagerLoop.page(pager.getCurrentItem());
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

    /** Shows {@code page} (a {@code PAGE_*}) the short way round the circle. */
    public void showPage(int page) {
        if (pager != null) fadeThrough(PagerLoop.nearest(pager.getCurrentItem(), page), null);
    }

    /** Contacts page filtered by a status (null = all), e.g. from a statistics legend row. */
    public void showContacts(@Nullable ConnectionStatus status) {
        if (pager == null) return;
        int item = PagerLoop.nearest(pager.getCurrentItem(), PAGE_CONTACTS);
        fadeThrough(
                item,
                () -> {
                    // FragmentStateAdapter tags its pages "f" + item id (= item position here).
                    Fragment page = getChildFragmentManager().findFragmentByTag("f" + item);
                    if (page instanceof ContactsFragment) {
                        ((ContactsFragment) page).showStatus(status);
                    }
                });
    }

    /**
     * A tap (tab, gear, Back) does not scroll through the pages in between: the current page fades
     * out, the pager jumps, the new page fades in from 97% while the indicator glides straight to
     * its tab (developer 2026-10-30: the scroll through the circle "бьёт по глазам"). Swipes keep
     * the pager's own scroll. {@code afterJump} runs once the target item is current.
     */
    private void fadeThrough(int item, @Nullable Runnable afterJump) {
        if (pager == null) return;
        if (item == pager.getCurrentItem() && !fading) {
            if (afterJump != null) afterJump.run();
            return;
        }
        if (!ValueAnimator.areAnimatorsEnabled()) {
            pager.setCurrentItem(item, false);
            if (afterJump != null) afterJump.run();
            return;
        }
        fading = true;
        pager.setUserInputEnabled(false);
        selectTab(PagerLoop.page(item));
        glideIndicator(PagerLoop.page(item));
        pager.animate().cancel();
        pager.animate()
                .alpha(0f)
                .setDuration(FADE_OUT_MS)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> jumpAndFadeIn(item, afterJump))
                .start();
    }

    private void jumpAndFadeIn(int item, @Nullable Runnable afterJump) {
        if (pager == null) return;
        pager.setCurrentItem(item, false);
        if (afterJump != null) afterJump.run();
        pager.setScaleX(FADE_IN_SCALE);
        pager.setScaleY(FADE_IN_SCALE);
        pager.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(FADE_IN_MS)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(this::endFade)
                .start();
    }

    private void endFade() {
        fading = false;
        if (pager == null) return;
        pager.setUserInputEnabled(true);
        moveIndicator(currentPage(), 0f);
    }

    /** Indicator from where it is now straight to {@code page}'s mark, over the whole fade. */
    private void glideIndicator(int page) {
        if (indicator == null || tabs[0] == null || gear == null) return;
        if (indicatorGlide != null) indicatorGlide.cancel();
        float fromLeft = indicator.getTranslationX();
        float fromWidth = indicator.getLayoutParams().width;
        float fromAlpha = indicator.getAlpha();
        float toLeft = targetLeft(page);
        float toWidth = targetWidth(page);
        float toAlpha = page == PAGE_SETTINGS ? 0f : 1f;
        ValueAnimator glide = ValueAnimator.ofFloat(0f, 1f);
        glide.setDuration(FADE_OUT_MS + FADE_IN_MS);
        glide.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        glide.addUpdateListener(
                a -> {
                    if (indicator == null) return;
                    float t = (float) a.getAnimatedValue();
                    ViewGroup.LayoutParams params = indicator.getLayoutParams();
                    params.width = Math.round(fromWidth + (toWidth - fromWidth) * t);
                    indicator.setLayoutParams(params);
                    indicator.setTranslationX(fromLeft + (toLeft - fromLeft) * t);
                    indicator.setAlpha(fromAlpha + (toAlpha - fromAlpha) * t);
                });
        indicatorGlide = glide;
        glide.start();
    }

    private static final class PagesAdapter extends FragmentStateAdapter {
        PagesAdapter(Fragment host) {
            super(host);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (PagerLoop.page(position)) {
                case PAGE_CONTACTS:
                    return new ContactsFragment();
                case PAGE_STATISTICS:
                    return new StatisticsFragment();
                case PAGE_SETTINGS:
                    return new SettingsFragment();
                default:
                    return new HomeFragment();
            }
        }

        @Override
        public int getItemCount() {
            return PagerLoop.ITEM_COUNT;
        }
    }
}
