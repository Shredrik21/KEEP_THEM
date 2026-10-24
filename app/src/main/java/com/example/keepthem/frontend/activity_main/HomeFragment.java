package com.example.keepthem.frontend.activity_main;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.GradientTextHelper;

import java.util.Calendar;

/** Home page of the pager: greeting, status counters and menu buttons. */
public class HomeFragment extends Fragment {

    /** Logo top margin from fragment_home.xml. */
    private static final int LOGO_TOP_DP = 90;

    private static final int LOGO_GAP_DP = 8;

    private View root;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        root = view;

        renderStatusCounts(StatusCounts.empty());
        MainViewModel viewModel =
                new ViewModelProvider(
                                this, AppContainer.from(requireContext()).getViewModelFactory())
                        .get(MainViewModel.class);
        viewModel
                .getStatusCounts()
                .observe(
                        getViewLifecycleOwner(),
                        counts -> {
                            renderStatusCounts(counts);
                            WelcomeMessageHelper.setWelcomeMessage(
                                    view.findViewById(R.id.welcome_card),
                                    counts,
                                    Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
                        });

        WelcomeMessageHelper.setDefaultWelcomeMessage(view.findViewById(R.id.welcome_card));

        GradientTextHelper.doGradientTextForLogo(view.findViewById(R.id.logo));
        GradientTextHelper.doGradientTextForButton(view.findViewById(R.id.contacts_button));
        GradientTextHelper.doGradientTextForButton(view.findViewById(R.id.add_contact_button));
        GradientTextHelper.doGradientTextForButton(view.findViewById(R.id.statistics_button));
        GradientTextHelper.doGradientTextForButton(view.findViewById(R.id.settings_button));

        view.findViewById(R.id.contacts_button)
                .setOnClickListener(v -> showPage(PagerFragment.PAGE_CONTACTS));
        view.findViewById(R.id.status_container_main_activity)
                .setOnClickListener(v -> showPage(PagerFragment.PAGE_CONTACTS));
        view.findViewById(R.id.statistics_button)
                .setOnClickListener(v -> showPage(PagerFragment.PAGE_STATISTICS));
        view.findViewById(R.id.settings_button)
                .setOnClickListener(v -> showPage(PagerFragment.PAGE_SETTINGS));
        view.findViewById(R.id.add_contact_button)
                .setOnClickListener(
                        v ->
                                NavHostFragment.findNavController(this)
                                        .navigate(R.id.action_pager_to_addContact));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        root = null;
    }

    /**
     * The tabs float over Home, so the page keeps its pre-tabs layout; the logo moves down only
     * when the tabs (status bar included) would overlap its usual 90dp top margin.
     */
    void keepLogoBelow(int tabsHeight) {
        if (root == null) return;
        View logo = root.findViewById(R.id.logo_container);
        float density = getResources().getDisplayMetrics().density;
        int margin =
                Math.max(
                        Math.round(LOGO_TOP_DP * density),
                        tabsHeight + Math.round(LOGO_GAP_DP * density));
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) logo.getLayoutParams();
        if (params.topMargin == margin) return;
        params.topMargin = margin;
        logo.setLayoutParams(params);
    }

    private void showPage(int page) {
        ((PagerFragment) requireParentFragment()).showPage(page);
    }

    private void renderStatusCounts(StatusCounts counts) {
        renderStatusCircle(R.id.hot_status, ConnectionStatus.HOT, counts);
        renderStatusCircle(R.id.warm_status, ConnectionStatus.WARM, counts);
        renderStatusCircle(R.id.chilly_status, ConnectionStatus.CHILLY, counts);
        renderStatusCircle(R.id.cold_status, ConnectionStatus.COLD, counts);
    }

    private void renderStatusCircle(int viewId, ConnectionStatus status, StatusCounts counts) {
        StatusCircleHelper.doCircle(root.findViewById(viewId), status, counts.get(status));
    }
}
