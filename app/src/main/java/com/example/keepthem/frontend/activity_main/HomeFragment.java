package com.example.keepthem.frontend.activity_main;

import android.animation.ValueAnimator;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.contact_detail.ChannelLauncher;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.ChannelGrid;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.example.keepthem.frontend.helpers.StatusTheme;
import com.example.keepthem.frontend.helpers.TalkLogger;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;

/**
 * Home of redesign W with the day quota (ADR-22, at most three people). Screen 1 while someone of
 * the quota is left: the most urgent one in a large card with its ways to get in touch and "Мы
 * пообщались", the rest of the quota as rows with a check, the quota talked to as chips and the day
 * bar "N из M". Screen 2 when nobody is left: a closed quota shows "3 из 3. Отличный вечер." under
 * "На сегодня всё" (others still out of touch) or "Все на связи" (texts.md 3.1); with nobody to
 * talk to, "Все на связи" and praise by hour; today's talks and the logo. "Мы пообщались" closes
 * the ring ({@link StatusRingView#CLOSE_MS}), then logs the talk with "Отменить" in the Snackbar;
 * the lists move with a quiet transition. When that talk closes the day, screen 2 ("Победная")
 * comes in as a sequence: the title lights up, then the praise, the rows and the logo rise in turn,
 * while MainActivity's warm light flares.
 */
public class HomeFragment extends Fragment {

    private static final float TITLE_GLOW_DP = 18f;
    private static final float TITLE_GLOW_ALPHA = 0.55f;

    /** Victory entrance: the title first, then each block below it, one beat apart. */
    private static final long TITLE_IN_MS = 700L;

    private static final long BLOCK_IN_MS = 520L;
    private static final long BLOCK_STEP_MS = 90L;
    private static final long FIRST_BLOCK_DELAY_MS = 260L;
    private static final float TITLE_FROM_SCALE = 0.9f;
    private static final float RISE_DP = 18f;

    /** Room for the title's glow around its text, from fragment_home.xml. */
    private static final float TITLE_PAD_DP = 32f;

    private MainViewModel model;
    @Nullable private HomeState shown;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (model != null) model.refresh(System.currentTimeMillis());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        shown = null;
        ViewModelProvider.Factory factory =
                AppContainer.from(requireContext()).getViewModelFactory();
        // Shared with MainActivity, which lights the whole app while the day is closed.
        model = new ViewModelProvider(requireActivity(), factory).get(MainViewModel.class);
        LogoInk.attach(view.findViewById(R.id.logo));
        view.findViewById(R.id.today_add)
                .setOnClickListener(
                        v ->
                                NavHostFragment.findNavController(this)
                                        .navigate(R.id.action_pager_to_addContact));
        view.findViewById(R.id.today_pick)
                .setOnClickListener(v -> ThreeClosestSheet.show(getChildFragmentManager()));
        render(view, HomeState.loading());
        model.getState()
                .observe(
                        getViewLifecycleOwner(),
                        state -> {
                            if (state.isFirstRun()) {
                                ThreeClosestSheet.showOnce(
                                        requireContext(), getChildFragmentManager());
                            }
                            render(view, state);
                        });
    }

    private void render(View root, HomeState state) {
        boolean animate =
                shown != null && shown.hasContacts() && ValueAnimator.areAnimatorsEnabled();
        boolean victory =
                animate && !shown.isAllGood() && state.isAllGood() && TalkLogger.justLogged();
        if (animate && !victory) {
            TransitionManager.beginDelayedTransition(
                    root.findViewById(R.id.home_content), new AutoTransition());
        }
        shown = state;
        // Until Room answers, the page stays an empty background: no first-run flash.
        root.findViewById(R.id.home_content)
                .setVisibility(state.loaded() ? View.VISIBLE : View.INVISIBLE);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        ((TextView) root.findViewById(R.id.welcome_card)).setText(HomeTexts.greeting(hour));

        boolean allGood = state.isAllGood();
        root.findViewById(R.id.today_start).setVisibility(visible(state.isFirstRun()));
        renderTitle(root.findViewById(R.id.home_title), state);
        renderProgress(root, state);
        renderPraise(root.findViewById(R.id.home_praise), state, hour, allGood);
        renderNow(root, state);
        renderAlso(root, state);
        renderToday(root, state, allGood);
        root.findViewById(R.id.home_footer).setVisibility(visible(allGood));
        if (victory) enterVictory(root);
    }

    /**
     * Screen 2 after the closing talk: the title grows in from 90% while its glow lights up, then
     * every visible block under it rises 18dp and fades in, one after another, the logo last.
     */
    private void enterVictory(View root) {
        PathInterpolator ease = new PathInterpolator(0.2f, 0f, 0f, 1f);
        TextView title = root.findViewById(R.id.home_title);
        int glow =
                StatusTheme.withAlpha(
                        ContextCompat.getColor(requireContext(), R.color.hot_orange),
                        TITLE_GLOW_ALPHA);
        title.setAlpha(0f);
        title.setScaleX(TITLE_FROM_SCALE);
        title.setScaleY(TITLE_FROM_SCALE);
        // Grows from the start of the text, which sits behind the title's glow padding.
        title.setPivotX(dp(TITLE_PAD_DP));
        title.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(TITLE_IN_MS)
                .setInterpolator(ease)
                .setUpdateListener(
                        a ->
                                title.setShadowLayer(
                                        Math.max(1f, dp(TITLE_GLOW_DP) * a.getAnimatedFraction()),
                                        0f,
                                        0f,
                                        glow))
                .withEndAction(() -> title.setShadowLayer(dp(TITLE_GLOW_DP), 0f, 0f, glow))
                .start();
        ViewGroup content = root.findViewById(R.id.home_content);
        ViewGroup doneRows = root.findViewById(R.id.home_done_list);
        long delay = FIRST_BLOCK_DELAY_MS;
        for (int i = content.indexOfChild(title) + 1; i < content.getChildCount(); i++) {
            View block = content.getChildAt(i);
            // The spacer has no id and nothing to show.
            if (block.getVisibility() != View.VISIBLE || block.getId() == View.NO_ID) continue;
            if (block == doneRows) {
                for (int row = 0; row < doneRows.getChildCount(); row++) {
                    rise(doneRows.getChildAt(row), delay, ease);
                    delay += BLOCK_STEP_MS;
                }
                continue;
            }
            rise(block, delay, ease);
            delay += BLOCK_STEP_MS;
        }
    }

    private void rise(View view, long delay, PathInterpolator ease) {
        view.setAlpha(0f);
        view.setTranslationY(dp(RISE_DP));
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(BLOCK_IN_MS)
                .setInterpolator(ease)
                .start();
    }

    private void renderTitle(TextView title, HomeState state) {
        title.setVisibility(visible(state.hasContacts()));
        if (state.isAllGood()) {
            title.setText(HomeTexts.allGoodTitle(state.isQuotaClosed(), state.othersOpen()));
            title.setTextColor(ContextCompat.getColor(requireContext(), R.color.all_good_title));
            int glow =
                    StatusTheme.withAlpha(
                            ContextCompat.getColor(requireContext(), R.color.hot_orange),
                            TITLE_GLOW_ALPHA);
            title.setShadowLayer(dp(TITLE_GLOW_DP), 0f, 0f, glow);
        } else {
            title.setText(R.string.w_home_title_open);
            title.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_text));
            title.setShadowLayer(0f, 0f, 0f, 0);
        }
    }

    /** "N из M" beside the bar on screen 1; screen 2 shows the full bar alone. */
    private void renderProgress(View root, HomeState state) {
        int goal = state.goal();
        root.findViewById(R.id.home_progress_row).setVisibility(visible(goal > 0));
        ((DayProgressView) root.findViewById(R.id.home_day_bar)).setProgress(state.done(), goal);
        TextView count = root.findViewById(R.id.home_day_count);
        count.setVisibility(visible(!state.isAllGood()));
        String text = getString(R.string.w_day_progress, state.done(), goal);
        SpannableString styled = new SpannableString(text);
        int end = String.valueOf(state.done()).length();
        styled.setSpan(
                new ForegroundColorSpan(
                        ContextCompat.getColor(requireContext(), R.color.primary_text)),
                0,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        styled.setSpan(new StyleSpan(Typeface.BOLD), 0, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        count.setText(styled);
    }

    /** Closed quota: "3 из 3. Отличный вечер."; nobody to talk to: the praise by hour. */
    private void renderPraise(TextView praise, HomeState state, int hour, boolean allGood) {
        String text = null;
        if (state.isQuotaClosed()) {
            text = HomeTexts.quotaDone(requireContext(), state.goal(), state.talksToday(), hour);
        } else if (allGood) {
            text = HomeTexts.praise(requireContext(), state.talksToday(), hour);
        }
        praise.setVisibility(visible(text != null));
        praise.setText(text);
    }

    /** Large card: the most urgent open contact. */
    private void renderNow(View root, HomeState state) {
        View card = root.findViewById(R.id.home_now_card);
        if (state.open().isEmpty()) {
            card.setVisibility(View.GONE);
            return;
        }
        card.setVisibility(View.VISIBLE);
        HomeState.Item item = state.open().get(0);
        StatusRingView ring = root.findViewById(R.id.home_now_ring);
        bindRing(ring, item);
        ((TextView) root.findViewById(R.id.home_now_name)).setText(item.name());
        TextView line = root.findViewById(R.id.home_now_line);
        line.setText(HomeTexts.openLine(requireContext(), item.status(), item.daysSilent()));
        line.setTextColor(
                ContextCompat.getColor(
                        requireContext(), ConnectionStatusColorHelper.textOf(item.status())));
        View header = root.findViewById(R.id.home_now_header);
        header.setContentDescription(item.name() + ", " + line.getText());
        header.setOnClickListener(v -> openContact(item.id()));
        ChannelGrid.bind(
                root.findViewById(R.id.home_now_channels),
                item.channels(),
                ContextCompat.getColor(
                        requireContext(), ConnectionStatusColorHelper.textOf(item.status())),
                new ChannelGrid.Listener() {
                    @Override
                    public void onOpen(ContactChannel channel) {
                        openChannel(item.id(), channel);
                    }

                    @Override
                    public void onAdd() {
                        openContact(item.id());
                    }
                });
        View talked = root.findViewById(R.id.home_now_talked);
        talked.setEnabled(true);
        talked.setContentDescription(getString(R.string.contact_mark_talked, item.name()));
        talked.setOnClickListener(v -> talk(item, ring, v));
    }

    /** "Также стоит пообщаться": every open contact after the first one. */
    private void renderAlso(View root, HomeState state) {
        List<HomeState.Item> rest =
                state.open().size() > 1 ? state.open().subList(1, state.open().size()) : List.of();
        root.findViewById(R.id.home_also_title).setVisibility(visible(!rest.isEmpty()));
        LinearLayout list = root.findViewById(R.id.home_also_list);
        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (HomeState.Item item : rest) {
            View row = inflater.inflate(R.layout.item_home_open_row, list, false);
            StatusRingView ring = row.findViewById(R.id.home_row_ring);
            bindRing(ring, item);
            String line = HomeTexts.openLine(requireContext(), item.status(), item.daysSilent());
            ((TextView) row.findViewById(R.id.home_row_name)).setText(item.name());
            ((TextView) row.findViewById(R.id.home_row_line)).setText(line);
            row.setContentDescription(item.name() + ", " + line);
            row.setOnClickListener(v -> openContact(item.id()));
            View check = row.findViewById(R.id.home_row_check);
            check.setContentDescription(getString(R.string.contact_mark_talked, item.name()));
            check.setOnClickListener(v -> talk(item, ring, v));
            list.addView(row);
        }
    }

    /** Screen 1: chips of today's goal talks. Screen 2: rows of everyone talked to today. */
    private void renderToday(View root, HomeState state, boolean allGood) {
        List<HomeState.Item> people = allGood ? state.talkedToday() : state.today();
        root.findViewById(R.id.home_today_title).setVisibility(visible(!people.isEmpty()));
        ViewGroup chips = root.findViewById(R.id.home_today_chips);
        LinearLayout rows = root.findViewById(R.id.home_done_list);
        chips.removeAllViews();
        rows.removeAllViews();
        chips.setVisibility(visible(!allGood && !people.isEmpty()));
        rows.setVisibility(visible(allGood && !people.isEmpty()));
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (HomeState.Item item : people) {
            View view;
            if (allGood) {
                view = inflater.inflate(R.layout.item_home_done_row, rows, false);
                bindRing(view.findViewById(R.id.home_done_ring), item);
                ((TextView) view.findViewById(R.id.home_done_name)).setText(item.name());
                String how = HomeTexts.how(requireContext(), item.lastChannelToday());
                ((TextView) view.findViewById(R.id.home_done_how)).setText(how);
                view.setContentDescription(how.isEmpty() ? item.name() : item.name() + ", " + how);
                rows.addView(view);
            } else {
                view = inflater.inflate(R.layout.item_home_today_chip, chips, false);
                bindRing(view.findViewById(R.id.home_chip_ring), item);
                ((TextView) view.findViewById(R.id.home_chip_name)).setText(item.name());
                view.setContentDescription(item.name());
                chips.addView(view);
            }
            view.setOnClickListener(v -> openContact(item.id()));
        }
    }

    private static void bindRing(StatusRingView ring, HomeState.Item item) {
        ring.setStatus(item.status(), item.daysSilent(), item.limitDays());
        ring.setInitial(item.name());
    }

    /** Closes the ring first, then logs the talk; the new state moves the lists. */
    private void talk(HomeState.Item item, StatusRingView ring, View button) {
        button.setEnabled(false);
        ring.animateClose();
        long delay = ValueAnimator.areAnimatorsEnabled() ? StatusRingView.CLOSE_MS : 0L;
        button.postDelayed(
                () -> {
                    if (getView() == null) return;
                    TalkLogger.log(
                            this,
                            null,
                            item.id(),
                            item.lastInteraction(),
                            item.name(),
                            null,
                            null,
                            null,
                            this::rerender);
                },
                delay);
    }

    /** A failed talk: back to the state before it, with the button active again. */
    private void rerender() {
        View root = getView();
        if (root != null && shown != null) render(root, shown);
    }

    private void openContact(UUID id) {
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_pager_to_contactDetail, ContactDetailFragment.args(id));
    }

    /** A meeting has no app to open: it goes to the contact card instead. */
    private void openChannel(UUID contactId, ContactChannel channel) {
        if (channel.getType() == ChannelType.MEET) {
            openContact(contactId);
            return;
        }
        if (!ChannelLauncher.open(requireContext(), channel)) {
            Feedback.error(requireView(), getString(R.string.channel_open_failed));
        }
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private static int visible(boolean shown) {
        return shown ? View.VISIBLE : View.GONE;
    }
}
