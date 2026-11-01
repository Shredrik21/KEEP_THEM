package com.example.keepthem.frontend.activity_statistics;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.activity_main.PagerFragment;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.contact_detail.DetailIcons;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.ContactTexts;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.frontend.helpers.StatusCopy;

import java.util.List;

/**
 * Statistics page in cards: share of contacts in touch (HOT + WARM) with the status scale,
 * interactions per week, channels of the last month, who is missing longest and, below it, who it
 * would be nice to talk to (CHILLY, with days since the talk; no forecasts).
 */
public class StatisticsFragment extends Fragment {
    private static final int DOT_PADDING_DP = 10;
    private static final int ROW_MIN_HEIGHT_DP = 48;
    private static final float OF_TOTAL_SCALE = 24f / 64f;

    public StatisticsFragment() {
        super(R.layout.fragment_statistics);
    }

    @Override
    public void onResume() {
        super.onResume();
        View view = getView();
        if (view == null) return;
        ((WeeklyBarsView) view.findViewById(R.id.stats_weekly)).playIn();
        ((StatusBarView) view.findViewById(R.id.stats_status_bar)).playIn();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        StatisticsViewModel viewModel =
                new ViewModelProvider(
                                this, AppContainer.from(requireContext()).getViewModelFactory())
                        .get(StatisticsViewModel.class);
        viewModel.getStatistics().observe(getViewLifecycleOwner(), stats -> render(view, stats));
    }

    private void render(View view, Statistics stats) {
        renderPulse(view, stats);
        ((TextView) view.findViewById(R.id.stats_week_count))
                .setText(String.valueOf(stats.interactionsLastWeek));
        ((TextView) view.findViewById(R.id.stats_week_caption))
                .setText(
                        getString(
                                R.string.stats_week_label,
                                RuPlurals.word(
                                        requireContext(),
                                        R.array.talks_word,
                                        stats.interactionsLastWeek)));
        ((TextView) view.findViewById(R.id.stats_month_count))
                .setText(String.valueOf(stats.interactionsLastMonth));
        ((TextView) view.findViewById(R.id.stats_month_caption))
                .setText(
                        getString(
                                R.string.stats_month_label,
                                RuPlurals.word(
                                        requireContext(),
                                        R.array.talks_word,
                                        stats.interactionsLastMonth)));
        ((WeeklyBarsView) view.findViewById(R.id.stats_weekly)).setWeekly(stats.weekly);
        renderChannels(view, stats);

        LinearLayout niceToTalk = view.findViewById(R.id.stats_cooling);
        niceToTalk.removeAllViews();
        if (stats.niceToTalk.isEmpty())
            niceToTalk.addView(caption(getString(R.string.stats_nobody_cooling)));
        for (Statistics.ContactDays item : stats.niceToTalk) {
            niceToTalk.addView(
                    openOnTap(
                            line(
                                    row(
                                            item.name,
                                            ContactTexts.daysAgo(requireContext(), item.days),
                                            R.color.brand_violet_text)),
                            item));
        }

        LinearLayout missing = view.findViewById(R.id.stats_missing);
        missing.removeAllViews();
        if (stats.missingLongest.isEmpty())
            missing.addView(caption(getString(R.string.statistics_nobody_missing)));
        for (Statistics.ContactDays item : stats.missingLongest) {
            missing.addView(
                    openOnTap(
                            line(
                                    row(
                                            item.name,
                                            RuPlurals.format(
                                                    requireContext(),
                                                    R.array.stats_missing_short,
                                                    item.days),
                                            R.color.cold_blue)),
                            item));
        }
    }

    private void renderPulse(View view, Statistics stats) {
        ((TextView) view.findViewById(R.id.stats_in_touch_percent))
                .setText(
                        stats.total == 0
                                ? getString(R.string.stats_no_data)
                                : inTouchOfTotal(stats.inTouch, stats.total));
        ((TextView) view.findViewById(R.id.stats_in_touch_caption))
                .setText(
                        stats.total == 0
                                ? getString(R.string.stats_empty)
                                : getString(R.string.w_stats_connected));
        ((StatusBarView) view.findViewById(R.id.stats_status_bar)).setCounts(stats.byStatus);
        LinearLayout legend = view.findViewById(R.id.stats_status_legend);
        legend.removeAllViews();
        ConnectionStatus[] statuses = ConnectionStatus.values();
        int[] counts = new int[statuses.length];
        for (int i = 0; i < statuses.length; i++) counts[i] = stats.byStatus.get(statuses[i]);
        int[] shares = Statistics.percentages(counts);
        for (ConnectionStatus status : statuses) {
            int count = counts[status.ordinal()];
            int percent = shares[status.ordinal()];
            TextView label =
                    row(
                            getString(StatusCopy.label(status)),
                            getString(R.string.stats_legend_row, count, percent),
                            R.color.primary_text);
            Drawable dot =
                    ContextCompat.getDrawable(requireContext(), R.drawable.statistics_dot).mutate();
            dot.setTint(
                    ContextCompat.getColor(
                            requireContext(), ConnectionStatusColorHelper.of(status)));
            label.setCompoundDrawablesRelativeWithIntrinsicBounds(dot, null, null, null);
            label.setCompoundDrawablePadding(dp(DOT_PADDING_DP));
            View legendLine = line(label);
            legendLine.setBackgroundResource(R.drawable.row_ripple);
            legendLine.setOnClickListener(
                    v -> ((PagerFragment) requireParentFragment()).showContacts(status));
            legend.addView(legendLine);
        }
    }

    /** "11 из 39": the count large (64sp), "из 39" at 24sp (spec, statistics card 1). */
    private static CharSequence inTouchOfTotal(int inTouch, int total) {
        String count = String.valueOf(inTouch);
        SpannableString text = new SpannableString(count + " из " + total);
        text.setSpan(
                new RelativeSizeSpan(OF_TOTAL_SCALE),
                count.length(),
                text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    /**
     * "Как общались за месяц": hidden until the first talk ever (with a channel or without); "За
     * месяц разговоров не было" when none fell into the last 30 days; otherwise "Чаще всего —
     * звонки" when one channel leads, a row per channel and, last, "Неизвестно" for talks without a
     * channel; bars are scaled to the largest row.
     */
    private void renderChannels(View view, Statistics stats) {
        List<ChannelShare.Row> rows = ChannelShare.rows(stats.byChannelLastMonth);
        view.findViewById(R.id.stats_channels_card)
                .setVisibility(stats.hasTalks ? View.VISIBLE : View.GONE);
        TextView headline = view.findViewById(R.id.stats_channels_headline);
        ChannelType favourite = ChannelShare.favourite(rows);
        headline.setVisibility(favourite == null ? View.GONE : View.VISIBLE);
        if (favourite != null) {
            headline.setText(
                    getString(R.string.stats_channels_favourite, getString(plural(favourite))));
        }
        LinearLayout container = view.findViewById(R.id.stats_channels);
        container.removeAllViews();
        int noChannel = stats.noChannelLastMonth;
        if (rows.isEmpty() && noChannel == 0) {
            container.addView(caption(getString(R.string.stats_channels_none_month)));
            return;
        }
        int max = ChannelShare.scaleMax(rows, noChannel);
        for (ChannelShare.Row row : rows) {
            container.addView(
                    channelRow(
                            container,
                            DetailIcons.of(row.type),
                            getString(channelLabel(row.type)),
                            row.count,
                            max,
                            0));
        }
        if (noChannel > 0) {
            container.addView(
                    channelRow(
                            container,
                            R.drawable.ic_help_outline,
                            getString(R.string.stats_channel_unknown),
                            noChannel,
                            max,
                            R.color.secondary_text));
        }
    }

    /** One row of "Как общались за месяц"; {@code barColor} 0 keeps the layout's hot_orange. */
    private View channelRow(
            LinearLayout container, int icon, String name, int count, int max, int barColor) {
        View item =
                LayoutInflater.from(requireContext())
                        .inflate(R.layout.item_stats_channel, container, false);
        ((ImageView) item.findViewById(R.id.stats_channel_icon)).setImageResource(icon);
        ((TextView) item.findViewById(R.id.stats_channel_name)).setText(name);
        ((TextView) item.findViewById(R.id.stats_channel_count)).setText(String.valueOf(count));
        View fill = item.findViewById(R.id.stats_channel_fill);
        if (barColor != 0) {
            fill.setBackgroundTintList(ColorStateList.valueOf(requireContext().getColor(barColor)));
        }
        weigh(fill, count);
        weigh(item.findViewById(R.id.stats_channel_rest), max - count);
        return item;
    }

    private static void weigh(View part, int weight) {
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) part.getLayoutParams();
        params.weight = weight;
        part.setLayoutParams(params);
    }

    /**
     * Builds a "label ... value" line and returns its label view; {@link #line} gives the line to
     * add to a container. {@code valueColor} 0 keeps the secondary text colour.
     */
    private TextView row(String label, String value, int valueColor) {
        LinearLayout line = new LinearLayout(requireContext());
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setMinimumHeight(dp(ROW_MIN_HEIGHT_DP));
        TextView labelView = new TextView(requireContext(), null, 0, R.style.DetailRow);
        labelView.setText(label);
        labelView.setMaxLines(1);
        labelView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        line.addView(
                labelView,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView valueView = new TextView(requireContext(), null, 0, R.style.DetailRow);
        valueView.setText(value);
        valueView.setTextColor(
                ContextCompat.getColor(
                        requireContext(), valueColor == 0 ? R.color.secondary_text : valueColor));
        line.addView(
                valueView,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        return labelView;
    }

    /** Makes a contact row open the contact screen. */
    private View openOnTap(View line, Statistics.ContactDays item) {
        line.setBackgroundResource(R.drawable.row_ripple);
        line.setOnClickListener(
                v ->
                        NavHostFragment.findNavController(this)
                                .navigate(
                                        R.id.action_pager_to_contactDetail,
                                        ContactDetailFragment.args(item.id)));
        return line;
    }

    private static View line(TextView label) {
        return (View) label.getParent();
    }

    private View caption(String text) {
        TextView view = new TextView(requireContext(), null, 0, R.style.StatsCaption);
        view.setText(text);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static int channelLabel(ChannelType channel) {
        switch (channel) {
            case CALL:
                return R.string.stats_channel_call;
            case TELEGRAM:
                return R.string.stats_channel_telegram;
            case VK:
                return R.string.stats_channel_vk;
            default:
                return R.string.stats_channel_meet;
        }
    }

    /** Channel in the headline: "звонки", "Telegram", "ВКонтакте", "встречи". */
    private static int plural(ChannelType channel) {
        switch (channel) {
            case CALL:
                return R.string.stats_channel_call_many;
            case TELEGRAM:
                return R.string.stats_channel_telegram;
            case VK:
                return R.string.stats_channel_vk;
            default:
                return R.string.stats_channel_meet_many;
        }
    }
}
