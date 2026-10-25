package com.example.keepthem.frontend.contact_detail;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.frontend.helpers.ContactTexts;

import java.util.List;

/** Views the contact screen builds per item: channel tiles, note cards, history rows. */
final class DetailRows {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final int TILE_HEIGHT_DP = 64;
    /** Tag of the "⋯" button inside a note card. */
    static final String MORE_TAG = "note_more";
    private static final int MORE_SIZE_DP = 48;
    private static final int TILE_GAP_DP = 8;
    private static final int ICON_DP = 18;
    private static final int ICON_GAP_DP = 2;
    private static final int CARD_GAP_DP = 8;
    private static final int DOT_DP = 8;
    private static final int OLD_HISTORY_DAYS = 30;

    private DetailRows() {}

    /**
     * Tile of a saved channel: monochrome icon over "Telegram" and, when known, the date of the
     * last talk there ("вчера"). Only the date: nothing is read from the chats.
     */
    static TextView channelTile(
            Context context, ContactChannel channel, boolean first, @Nullable String lastTalk) {
        TextView tile = new TextView(context, null, 0, R.style.ChannelTile);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(context, TILE_HEIGHT_DP), 1f);
        if (!first) params.setMarginStart(dp(context, TILE_GAP_DP));
        tile.setLayoutParams(params);
        String label =
                channel.getType() == ChannelType.CALL
                        ? context.getString(R.string.channel_action_call)
                        : context.getString(ContactDetailFragment.channelLabel(channel.getType()));
        tile.setText(lastTalk == null ? label : label + "\n" + lastTalk);
        Drawable icon = ContextCompat.getDrawable(context, channelIcon(channel.getType())).mutate();
        int size = dp(context, ICON_DP);
        icon.setBounds(0, 0, size, size);
        icon.setTint(ContextCompat.getColor(context, channelColor(channel.getType())));
        tile.setCompoundDrawablesRelative(null, icon, null, null);
        tile.setCompoundDrawablePadding(dp(context, ICON_GAP_DP));
        tile.setContentDescription(tile.getText() + " " + channel.getHandle());
        return tile;
    }

    @DrawableRes
    static int channelIcon(ChannelType type) {
        return DetailIcons.of(type);
    }

    /** Channel icons are monochrome (verdict C, item 16). */
    @ColorRes
    private static int channelColor(ChannelType type) {
        return R.color.primary_text;
    }

    /** "вчера" / "4 дн. назад" of the newest interaction on that channel; null if none. */
    @Nullable
    static String lastTalk(
            Context context, List<Interaction> history, ChannelType type, long now) {
        if (history == null) return null;
        for (Interaction interaction : history) {
            if (interaction.getChannel() == type) {
                long days = Math.max(0, (now - interaction.getTimestamp()) / DAY_MS);
                return ContactTexts.daysAgo(context, days);
            }
        }
        return null;
    }

    /** Note card: title and, for a dated note, "Напомню 12.11 10:00". */
    static LinearLayout noteCard(Context context, Note note) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout card = row;
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.contact_row_background);
        int padH = dp(context, 14);
        int padV = dp(context, 12);
        card.setPadding(padH, padV, padH, padV);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, CARD_GAP_DP);
        card.setLayoutParams(params);

        TextView title = text(context, note.getTitle(), 15, R.color.primary_text);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        texts.addView(title);
        if (note.getNotificationDate() > 0) {
            texts.addView(
                    text(
                            context,
                            context.getString(
                                    R.string.detail_note_reminder_set,
                                    DateFormat.format("dd.MM HH:mm", note.getNotificationDate())),
                            13,
                            R.color.secondary_text));
        }
        row.addView(
                texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        android.widget.ImageButton more = new android.widget.ImageButton(context);
        more.setTag(MORE_TAG);
        more.setImageResource(R.drawable.ic_more);
        more.setImageTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.secondary_text)));
        android.util.TypedValue ripple = new android.util.TypedValue();
        context.getTheme()
                .resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true);
        more.setBackgroundResource(ripple.resourceId);
        more.setContentDescription(context.getString(R.string.note_more, note.getTitle()));
        int size = dp(context, MORE_SIZE_DP);
        row.addView(more, new LinearLayout.LayoutParams(size, size));
        return card;
    }

    /**
     * Note for the "from your notes" card: the nearest upcoming reminder, else the newest note;
     * null when there are no notes.
     */
    @Nullable
    static Note hintNote(List<Note> notes, long now) {
        if (notes == null || notes.isEmpty()) return null;
        Note nearest = null;
        for (Note note : notes) {
            long date = note.getNotificationDate();
            if (date < now) continue;
            if (nearest == null || date < nearest.getNotificationDate()) nearest = note;
        }
        return nearest != null ? nearest : notes.get(0);
    }

    /**
     * History row: a dot (the newest in hot_orange), what happened and when. Rows logged from a
     * channel show only the channel; a comment shows only on manual rows.
     */
    static LinearLayout historyRow(
            Context context, Interaction interaction, boolean newest, long now) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padV = dp(context, 8);
        row.setPadding(0, padV, 0, padV);

        View dot = new View(context);
        LinearLayout.LayoutParams dotParams =
                new LinearLayout.LayoutParams(dp(context, DOT_DP), dp(context, DOT_DP));
        dotParams.setMarginEnd(dp(context, 12));
        dot.setLayoutParams(dotParams);
        dot.setBackgroundResource(R.drawable.dot_8dp);
        dot.setBackgroundTintList(
                ColorStateList.valueOf(
                        ContextCompat.getColor(
                                context, newest ? R.color.hot_orange : R.color.divider)));
        row.addView(dot);

        TextView what = text(context, describe(context, interaction), 14, R.color.primary_text);
        what.setLayoutParams(
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(what);
        row.addView(text(context, when(context, interaction, now), 13, R.color.secondary_text));
        return row;
    }

    private static String describe(Context context, Interaction interaction) {
        ChannelType channel = interaction.getChannel();
        if (channel == null) {
            String manual = context.getString(R.string.history_manual);
            return interaction.getComment() == null
                    ? manual
                    : manual + " · " + interaction.getComment();
        }
        String label = context.getString(ContactDetailFragment.channelLabel(channel));
        if (channel == ChannelType.TELEGRAM || channel == ChannelType.VK) {
            return context.getString(R.string.history_message, label);
        }
        return label;
    }

    private static String when(Context context, Interaction interaction, long now) {
        long days = Math.max(0, (now - interaction.getTimestamp()) / DAY_MS);
        if (days > OLD_HISTORY_DAYS) {
            return DateFormat.format("dd.MM.yyyy", interaction.getTimestamp()).toString();
        }
        return ContactTexts.daysAgo(context, days);
    }

    static TextView text(Context context, String value, int sp, @ColorRes int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(ContextCompat.getColor(context, color));
        return view;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
