package com.example.keepthem.frontend.activity_main;

import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.keepthem.R;
import com.example.keepthem.frontend.activity_contacts.ContactsFragment;
import com.example.keepthem.frontend.activity_settings.SettingsFragment;
import com.example.keepthem.frontend.activity_statistics.StatisticsFragment;

/**
 * Start destination of nav_graph: swipeable pages Home → Contacts → Statistics → Settings. Back on
 * any page but Home returns to Home; on Home it falls through to the activity (exit).
 */
public class PagerFragment extends Fragment {

    public static final int PAGE_HOME = 0;
    public static final int PAGE_CONTACTS = 1;
    public static final int PAGE_STATISTICS = 2;
    public static final int PAGE_SETTINGS = 3;
    private static final int PAGE_COUNT = 4;

    private ViewPager2 pager;

    public PagerFragment() {
        super(R.layout.fragment_pager);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        pager = view.findViewById(R.id.pager);
        pager.setAdapter(new PagesAdapter(this));
        pager.setOffscreenPageLimit(PAGE_COUNT - 1);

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
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        pager = null;
    }

    public void showPage(int page) {
        if (pager != null) pager.setCurrentItem(page);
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
                case PAGE_SETTINGS:
                    return new SettingsFragment();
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
