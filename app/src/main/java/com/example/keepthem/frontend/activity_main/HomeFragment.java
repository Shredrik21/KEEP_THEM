package com.example.keepthem.frontend.activity_main;

import android.os.Bundle;
import android.widget.TextView;
import android.view.animation.DecelerateInterpolator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.activity_contacts.ContactAdapter;
import com.example.keepthem.frontend.activity_contacts.ContactListItem;
import com.example.keepthem.frontend.activity_contacts.ContactsViewModel;
import com.example.keepthem.frontend.contact_detail.ChannelLauncher;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.frontend.helpers.GradientTextHelper;
import com.example.keepthem.frontend.helpers.StatusCopy;
import com.example.keepthem.frontend.helpers.TalkLogger;

import java.util.Calendar;
import java.util.List;

/**
 * First page "Сегодня": greeting, status counters and up to {@link TodayPicker#LIMIT} people who
 * wait to hear from you, each with the one-tap "we talked" check (undo in the Snackbar).
 */
public class HomeFragment extends Fragment {

    /** Smallest gap between the tabs and the logo. */
    private static final int LOGO_TOP_DP = 24;

    private static final int LOGO_GAP_DP = 8;

    private static final float ZERO_DOT_ALPHA = 0.35f;
    private static final long COUNT_UP_MS = 400L;

    private View root;
    /** The count-up plays once, on the first real numbers. */
    private boolean countedUp;
    private ContactAdapter today;
    private ContactsViewModel model;

    @Override
    public void onStart() {
        super.onStart();
        if (model != null) model.refresh(System.currentTimeMillis());
    }

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        root = view;
        ViewModelProvider.Factory factory =
                AppContainer.from(requireContext()).getViewModelFactory();

        renderStatusCounts(StatusCounts.empty());
        // One source for counters and the "Сегодня" list, so a check or undo updates both together.
        model = new ViewModelProvider(this, factory).get(ContactsViewModel.class);
        model.getStatusCounts()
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

        today = new ContactAdapter(this::openContact, this::logTalk, this::openChannel);
        RecyclerView list = view.findViewById(R.id.today_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(today);
        View empty = view.findViewById(R.id.today_empty);
        View start = view.findViewById(R.id.today_start);
        view.findViewById(R.id.today_add)
                .setOnClickListener(
                        v ->
                                NavHostFragment.findNavController(this)
                                        .navigate(R.id.action_pager_to_addContact));
        view.findViewById(R.id.today_pick)
                .setOnClickListener(v -> ThreeClosestSheet.show(getChildFragmentManager()));
        model.getContacts()
                .observe(
                        getViewLifecycleOwner(),
                        items -> {
                            List<ContactListItem> picked =
                                    TodayPicker.pick(items, TodayPicker.LIMIT);
                            today.submitList(picked);
                            boolean noContacts = items.isEmpty();
                            if (noContacts) {
                                ThreeClosestSheet.showOnce(
                                        requireContext(), getChildFragmentManager());
                            }
                            start.setVisibility(noContacts ? View.VISIBLE : View.GONE);
                            empty.setVisibility(
                                    picked.isEmpty() && !noContacts ? View.VISIBLE : View.GONE);
                        });

        view.findViewById(R.id.status_container_main_activity)
                .setOnClickListener(v -> showPage(PagerFragment.PAGE_CONTACTS));
        view.findViewById(R.id.today_all_contacts)
                .setOnClickListener(v -> showPage(PagerFragment.PAGE_CONTACTS));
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
        int margin = tabsHeight + Math.round(LOGO_TOP_DP * density);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) logo.getLayoutParams();
        if (params.topMargin == margin) return;
        params.topMargin = margin;
        logo.setLayoutParams(params);
    }

    private void showPage(int page) {
        ((PagerFragment) requireParentFragment()).showPage(page);
    }

    private void openContact(ContactListItem item) {
        NavHostFragment.findNavController(this)
                .navigate(
                        R.id.action_pager_to_contactDetail,
                        ContactDetailFragment.args(item.getId()));
    }

    private void openChannel(ContactListItem item) {
        if (item.getQuickChannel() == null) return;
        if (!ChannelLauncher.open(requireContext(), item.getQuickChannel())) {
            Feedback.error(requireView(), getString(R.string.channel_open_failed));
        }
    }

    /** A failed quick check: rebind so its button is active again. */
    private void refreshRows() {
        if (today != null) today.notifyDataSetChanged();
    }

    private void logTalk(ContactListItem item) {
        TalkLogger.log(
                this,
                null,
                item.getId(),
                item.getLastInteraction(),
                item.getName(),
                null,
                null,
                null,
                this::refreshRows);
    }

    private void renderStatusCounts(StatusCounts counts) {
        renderStatusCircle(R.id.hot_status, ConnectionStatus.HOT, counts);
        renderStatusCircle(R.id.warm_status, ConnectionStatus.WARM, counts);
        renderStatusCircle(R.id.chilly_status, ConnectionStatus.CHILLY, counts);
        renderStatusCircle(R.id.cold_status, ConnectionStatus.COLD, counts);
        if (counts.get(ConnectionStatus.HOT) + counts.get(ConnectionStatus.WARM)
                        + counts.get(ConnectionStatus.CHILLY) + counts.get(ConnectionStatus.COLD) > 0) {
            countedUp = true;
        }
    }

    private void renderStatusCircle(int viewId, ConnectionStatus status, StatusCounts counts) {
        View circle = root.findViewById(viewId);
        int count = counts.get(status);
        StatusCircleHelper.doCircle(circle, status, count);
        TextView number = circle.findViewById(R.id.countText);
        circle.findViewById(R.id.circleView).setAlpha(count == 0 ? ZERO_DOT_ALPHA : 1f);
        number.setTextColor(
                ContextCompat.getColor(
                        requireContext(), count == 0 ? R.color.secondary_text : R.color.primary_text));
        if (!countedUp && count > 0 && ValueAnimator.areAnimatorsEnabled()) {
            ValueAnimator up = ValueAnimator.ofInt(0, count);
            up.setDuration(COUNT_UP_MS);
            up.setInterpolator(new DecelerateInterpolator());
            up.addUpdateListener(a -> number.setText(String.valueOf(a.getAnimatedValue())));
            up.start();
        }
        circle.setContentDescription(
                getString(R.string.status_count_description, getString(StatusCopy.label(status)), counts.get(status)));
        circle.setOnClickListener(
                v -> ((PagerFragment) requireParentFragment()).showContacts(status));
    }
}
