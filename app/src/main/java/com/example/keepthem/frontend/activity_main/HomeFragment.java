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
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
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
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.contact_detail.ChannelLauncher;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.ChannelGrid;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.Entrance;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.frontend.helpers.HoldTalkLayout;
import com.example.keepthem.frontend.helpers.ReminderPick;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.example.keepthem.frontend.helpers.StatusTheme;
import com.example.keepthem.frontend.helpers.TalkLogger;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Home of redesign W with the day quota (ADR-22, at most three people). Screen 1 while someone of
 * the quota is left: the most urgent one in a large card with its ways to get in touch and "Мы
 * пообщались", the rest of the quota as rows with a check, the quota talked to as chips and the day
 * bar "N из M". Screen 2 when nobody is left: a closed quota shows "Остальные — завтра." under "На
 * сегодня всё" (others still out of touch) or "Все на связи" (texts.md 3.1); with nobody to talk
 * to, "Все на связи" and the talk count of the day; today's talks and the logo. "Мы пообщались"
 * closes the ring ({@link StatusRingView#CLOSE_MS}), then logs the talk with "Отменить" in the
 * Snackbar; the lists move with a quiet transition. When that talk closes the day, screen 2
 * ("Победная") comes in as a sequence: the title lights up, then the praise, the rows and the logo
 * rise in turn, while MainActivity's warm light flares.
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

    /*
     * Page entrance (spec motion-home-contacts, item 1): greeting, title and day bar first, then
     * the card with its ring, days and the sheen of the button, then the blocks below one by one.
     * Shifts stay within 6–8dp and nothing starts transparent (developer 2026-10-31).
     */
    private static final int HEAD_BLOCKS = 3;
    private static final float HEAD_RISE_DP = 6f;
    private static final long HEAD_MS = 320L;
    private static final long HEAD_STEP_MS = 50L;
    private static final long BAR_DELAY_MS = 120L;
    private static final float CARD_RISE_DP = 8f;
    private static final long CARD_MS = 420L;
    private static final long CARD_DELAY_MS = 160L;
    private static final long CARD_RING_DELAY_MS = 260L;
    private static final long COUNT_MS = 700L;
    private static final long SHEEN_MS = 700L;
    private static final long SHEEN_DELAY_MS = 900L;
    private static final float SHEEN_SHARE = 0.35f;
    private static final float SHEEN_FROM = -0.4f;
    private static final float SHEEN_TO = 1.1f;
    private static final float BLOCK_RISE_DP = 8f;
    private static final long BLOCKS_FROM_MS = 420L;
    private static final long RINGS_FROM_MS = 520L;
    private static final long BLOCK_STEP_MS_IN = 60L;

    /** Corners of the portrait card (PortraitCardDrawable). */
    private static final float CARD_RADIUS_DP = 28f;

    /** Ordinary return to the page: the rings only finish drawing from 70% of their length. */
    private static final float SOFT_RING_FROM = 0.7f;

    /**
     * The state the full entrance last played for, shared by every copy of the page in the endless
     * pager: the full entrance plays on the first show of the session and when the data has changed
     * since; otherwise the rings only redraw softly.
     */
    @Nullable private static List<Object> entered;

    private MainViewModel model;
    @Nullable private HomeState shown;

    /** The page came on screen and plays its entrance as soon as the data is there. */
    private boolean entrancePending;

    @Nullable private ValueAnimator counting;
    @Nullable private ConnectionStatus cardStatus;

    /** Reminders picked per person (ReminderPick), for the note line and the bell marks. */
    private Map<UUID, ReminderPick.Reminder> reminders = Collections.emptyMap();

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (model != null) model.refresh(System.currentTimeMillis());
    }

    @Override
    public void onResume() {
        super.onResume();
        entrancePending = true;
        View root = getView();
        if (root != null && shown != null && shown.loaded()) playEntrance(root);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        shown = null;
        cardStatus = null;
        view.findViewById(R.id.home_now_talked).setClipToOutline(true);
        // The hold fills the whole card (radius 28dp, PortraitCardDrawable).
        ((HoldTalkLayout) view.findViewById(R.id.home_now_hold))
                .setFillTarget(view.findViewById(R.id.home_now_card), CARD_RADIUS_DP);
        ViewModelProvider.Factory factory =
                AppContainer.from(requireContext()).getViewModelFactory();
        // Shared with MainActivity, which lights the whole app while the day is closed.
        model = new ViewModelProvider(requireActivity(), factory).get(MainViewModel.class);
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
        model.getReminders()
                .observe(
                        getViewLifecycleOwner(),
                        notes -> {
                            reminders = ReminderPick.byContact(notes);
                            if (shown != null) draw(view, shown);
                        });
    }

    private void render(View root, HomeState state) {
        // The same state again (onStart's refresh) would rebuild the rows under a running entrance.
        if (state.equals(shown)) return;
        draw(root, state);
        if (entrancePending && state.loaded()) playEntrance(root);
    }

    private void draw(View root, HomeState state) {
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
        renderPraise(root.findViewById(R.id.home_praise), state, allGood);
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

    /**
     * Entrance when the page comes on screen (spec motion-home-contacts, item 1). onResume comes
     * once the pager has settled on the page, so it is already visible. The full entrance plays on
     * the first show of the session or with new data, after the layout of the new state and before
     * its first frame; an ordinary return only redraws the rings softly.
     */
    private void playEntrance(View root) {
        entrancePending = false;
        if (!Entrance.enabled() || shown == null) return;
        ViewGroup content = root.findViewById(R.id.home_content);
        List<Object> key = entranceKey(shown);
        if (key.equals(entered)) {
            ringsIn(content, 0L, SOFT_RING_FROM);
            return;
        }
        entered = key;
        content.getViewTreeObserver()
                .addOnPreDrawListener(
                        new ViewTreeObserver.OnPreDrawListener() {
                            @Override
                            public boolean onPreDraw() {
                                content.getViewTreeObserver().removeOnPreDrawListener(this);
                                if (getView() != null) enter(root, content);
                                return true;
                            }
                        });
        content.invalidate();
    }

    /**
     * What the page shows, for "has the data changed": the day bar and who is in which list with
     * their rings. Channels are left out: ContactChannel has no equals.
     */
    private static List<Object> entranceKey(HomeState state) {
        List<Object> key = new ArrayList<>();
        key.add(state.goal());
        key.add(state.done());
        key.add(state.isAllGood());
        for (List<HomeState.Item> people : List.of(state.open(), state.today())) {
            for (HomeState.Item item : people) {
                key.add(List.of(item.id(), item.status(), item.daysSilent()));
            }
            key.add("|");
        }
        return key;
    }

    private void enter(View root, ViewGroup content) {
        View card = root.findViewById(R.id.home_now_hold);
        int head = 0;
        int step = 0;
        for (int i = 0; i < content.getChildCount(); i++) {
            View block = content.getChildAt(i);
            // The spacer has no id and nothing to show.
            if (block.getVisibility() != View.VISIBLE || block.getId() == View.NO_ID) continue;
            if (head < HEAD_BLOCKS) {
                Entrance.rise(block, HEAD_RISE_DP, HEAD_MS, head * HEAD_STEP_MS);
                head++;
            } else if (block == card) {
                enterCard(root, card);
            } else if (block.getId() == R.id.home_also_list
                    || block.getId() == R.id.home_done_list
                    || block.getId() == R.id.home_today_chips) {
                ViewGroup rows = (ViewGroup) block;
                // Chips come in with their row; also and done rows one after another.
                boolean chips = block.getId() == R.id.home_today_chips;
                if (chips) Entrance.rise(block, BLOCK_RISE_DP, HEAD_MS, blockDelay(step));
                for (int r = 0; r < rows.getChildCount(); r++) {
                    View row = rows.getChildAt(r);
                    if (!chips) Entrance.rise(row, BLOCK_RISE_DP, HEAD_MS, blockDelay(step));
                    ringsIn(row, RINGS_FROM_MS + (step + r) * BLOCK_STEP_MS_IN);
                    if (!chips) step++;
                }
                if (chips) step++;
            } else {
                Entrance.rise(block, BLOCK_RISE_DP, HEAD_MS, blockDelay(step));
                step++;
            }
        }
        ((DayProgressView) root.findViewById(R.id.home_day_bar)).playIn(BAR_DELAY_MS);
    }

    private static long blockDelay(int step) {
        return BLOCKS_FROM_MS + step * BLOCK_STEP_MS_IN;
    }

    /**
     * The card rises, its ring draws itself in, the days count up, then one sheen on the button.
     */
    private void enterCard(View root, View card) {
        if (shown == null || shown.open().isEmpty()) return;
        Entrance.rise(card, CARD_RISE_DP, CARD_MS, CARD_DELAY_MS);
        ((StatusRingView) root.findViewById(R.id.home_now_ring)).playIn(CARD_RING_DELAY_MS);
        HomeState.Item item = shown.open().get(0);
        TextView line = root.findViewById(R.id.home_now_line);
        stopCounting();
        counting =
                Entrance.countUp(
                        item.daysSilent(),
                        COUNT_MS,
                        CARD_DELAY_MS,
                        n -> line.setText(nowLine(item, n)));
        sheen(root.findViewById(R.id.home_now_talked), root.findViewById(R.id.home_now_sheen));
    }

    private void sheen(View button, View sheen) {
        int width = button.getWidth();
        if (width == 0) return;
        ViewGroup.LayoutParams params = sheen.getLayoutParams();
        params.width = Math.round(width * SHEEN_SHARE);
        sheen.setLayoutParams(params);
        sheen.animate().cancel();
        sheen.setTranslationX(SHEEN_FROM * width);
        sheen.setVisibility(View.VISIBLE);
        sheen.animate()
                .translationX(SHEEN_TO * width)
                .setStartDelay(SHEEN_DELAY_MS)
                .setDuration(SHEEN_MS)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> sheen.setVisibility(View.INVISIBLE))
                .start();
    }

    /** Every ring inside {@code view} draws itself in after {@code delay}. */
    private static void ringsIn(View view, long delay) {
        ringsIn(view, delay, 0f);
    }

    /** Every ring inside {@code view} draws itself in from {@code from} of its length. */
    private static void ringsIn(View view, long delay, float from) {
        if (view instanceof StatusRingView) {
            ((StatusRingView) view).playIn(delay, from);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ringsIn(group.getChildAt(i), delay, from);
            }
        }
    }

    private void stopCounting() {
        ValueAnimator running = counting;
        counting = null;
        if (running != null) running.cancel();
    }

    /**
     * "25 дней без связи" in one line with the number in the person's status colour. The row lines
     * ("Давно не общались · 25 дней") do not fit beside the 88dp ring (spec motion-home-contacts:
     * an existing caption, one line).
     */
    private CharSequence nowLine(HomeState.Item item, long days) {
        String text = RuPlurals.format(requireContext(), R.array.days_silence, days);
        SpannableString styled = new SpannableString(text);
        String number = String.valueOf(days);
        int start = text.indexOf(number);
        if (start >= 0) {
            styled.setSpan(
                    new ForegroundColorSpan(
                            ContextCompat.getColor(
                                    requireContext(),
                                    ConnectionStatusColorHelper.textOf(item.status()))),
                    start,
                    start + number.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return styled;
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

    /** Closed quota: "Остальные — завтра."; nobody to talk to: the talk count of the day. */
    private void renderPraise(TextView praise, HomeState state, boolean allGood) {
        String text = null;
        if (state.isQuotaClosed()) {
            text = HomeTexts.quotaDone(requireContext(), state.othersOpen(), state.talksToday());
        } else if (allGood) {
            text = HomeTexts.praise(requireContext(), state.talksToday());
        }
        praise.setVisibility(visible(text != null));
        praise.setText(text);
    }

    /** Large card: the most urgent open contact. */
    private void renderNow(View root, HomeState state) {
        HoldTalkLayout hold = root.findViewById(R.id.home_now_hold);
        stopCounting();
        if (state.open().isEmpty()) {
            hold.setVisibility(View.GONE);
            hold.setListener(null);
            return;
        }
        hold.setVisibility(View.VISIBLE);
        HomeState.Item item = state.open().get(0);
        if (item.status() != cardStatus) {
            cardStatus = item.status();
            root.findViewById(R.id.home_now_card)
                    .setBackground(new PortraitCardDrawable(requireContext(), item.status()));
        }
        StatusRingView ring = root.findViewById(R.id.home_now_ring);
        bindRing(ring, item);
        ((TextView) root.findViewById(R.id.home_now_name)).setText(item.name());
        TextView line = root.findViewById(R.id.home_now_line);
        line.setText(nowLine(item, item.daysSilent()));
        View header = root.findViewById(R.id.home_now_header);
        header.setContentDescription(item.name() + ", " + line.getText());
        header.setOnClickListener(v -> openContact(item.id()));
        ChannelGrid.bind(
                root.findViewById(R.id.home_now_channels),
                item.channels(),
                model.favouriteChannel(item.id(), item.channels()),
                ContextCompat.getColor(
                        requireContext(), ConnectionStatusColorHelper.textOf(item.status())),
                channel -> openChannel(item.id(), channel));
        renderNote(root, item);
        View talked = root.findViewById(R.id.home_now_talked);
        talked.setEnabled(true);
        talked.setContentDescription(getString(R.string.contact_mark_talked, item.name()));
        talked.setOnClickListener(v -> talk(item, ring, v));
        hold.setListener(() -> talk(item, ring, talked));
    }

    /**
     * The reminder line of card A: the person's note picked by {@link ReminderPick}, its date
     * ("сегодня", "вчера", "3 ноября") and "+N" for more; gone without a reminder.
     */
    private void renderNote(View root, HomeState.Item item) {
        View row = root.findViewById(R.id.home_now_note);
        ReminderPick.Reminder reminder = reminders.get(item.id());
        if (reminder == null) {
            row.setVisibility(View.GONE);
            return;
        }
        row.setVisibility(View.VISIBLE);
        TextView title = root.findViewById(R.id.home_now_note_title);
        TextView when = root.findViewById(R.id.home_now_note_when);
        TextView more = root.findViewById(R.id.home_now_note_more);
        title.setText(reminder.note().getTitle());
        when.setText(
                ReminderPick.when(
                        requireContext(),
                        reminder.note().getNotificationDate(),
                        System.currentTimeMillis()));
        more.setVisibility(visible(reminder.more() > 0));
        more.setText("+" + reminder.more());
        row.setContentDescription(title.getText() + ", " + when.getText());
        // The contact card has no entry straight to its notes yet: it opens at the top.
        row.setOnClickListener(v -> openContact(item.id()));
    }

    /** The bell mark on a mini ring: a note reminder is due today or overdue. */
    private void markReminder(StatusRingView ring, UUID contactId) {
        ReminderPick.Reminder reminder = reminders.get(contactId);
        ring.setReminderMark(
                reminder != null
                        && reminder.isDue(ReminderPick.endOfToday(System.currentTimeMillis())));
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
            HoldTalkLayout row =
                    (HoldTalkLayout) inflater.inflate(R.layout.item_home_open_row, list, false);
            StatusRingView ring = row.findViewById(R.id.home_row_ring);
            bindRing(ring, item);
            markReminder(ring, item.id());
            String line = HomeTexts.openLine(requireContext(), item.status(), item.daysSilent());
            ((TextView) row.findViewById(R.id.home_row_name)).setText(item.name());
            ((TextView) row.findViewById(R.id.home_row_line)).setText(line);
            View card = row.findViewById(R.id.home_row_card);
            card.setContentDescription(item.name() + ", " + line);
            card.setOnClickListener(v -> openContact(item.id()));
            View check = row.findViewById(R.id.home_row_check);
            check.setContentDescription(getString(R.string.contact_mark_talked, item.name()));
            check.setOnClickListener(v -> talk(item, ring, v));
            row.setListener(() -> talk(item, ring, check));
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
        // A hold and a tap on one row: one talk.
        if (!button.isEnabled()) return;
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
        if (root != null && shown != null) draw(root, shown);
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
