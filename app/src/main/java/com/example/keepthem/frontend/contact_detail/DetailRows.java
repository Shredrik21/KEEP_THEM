package com.example.keepthem.frontend.contact_detail;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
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
import com.example.keepthem.frontend.helpers.StatusTheme;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Views the W contact card builds per item: "Связаться" tiles, note cards, history rows. Views that
 * take the status colour are marked with a {@link Paint} role under {@code R.id.w_paint}; the card
 * repaints them all through {@link #paint} while it flows between statuses.
 */
final class DetailRows {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    /** Tag of the "⋯" button inside a note card. */
    static final String MORE_TAG = "note_more";

    private static final int TILE_HEIGHT_DP = 72;
    private static final int TILE_RADIUS_DP = 16;
    private static final int TILE_GAP_DP = 4;
    private static final int TILE_ICON_DP = 20;
    private static final int NOTE_RADIUS_DP = 16;
    private static final int BELL_DP = 14;
    private static final int MORE_SIZE_DP = 44;
    private static final int CARD_GAP_DP = 8;
    private static final int DOT_DP = 8;
    private static final float DASH_DP = 4f;
    private static final float DASH_GAP_DP = 3f;
    private static final int RECENT_DAYS = 30;
    private static final Locale RU = new Locale("ru");

    /** How a view takes the status colour. */
    enum Paint {
        /** Tile or card: 5% fill and 28% border. */
        SURFACE,
        /** "+ Способ связи": no fill, dashed 28% border. */
        DASHED,
        /** Icon or text in the light status colour. */
        ACCENT
    }

    private DetailRows() {}

    /** Colours every marked view under {@code root} with the theme. */
    static void paint(View root, StatusTheme theme) {
        Object role = root.getTag(R.id.w_paint);
        if (role instanceof Paint) apply(root, (Paint) role, theme);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) paint(group.getChildAt(i), theme);
        }
    }

    private static void apply(View view, Paint role, StatusTheme theme) {
        float density = view.getResources().getDisplayMetrics().density;
        int stroke = Math.max(1, Math.round(density));
        switch (role) {
            case SURFACE:
                GradientDrawable fill = (GradientDrawable) view.getBackground();
                fill.setColor(theme.tile);
                fill.setStroke(stroke, theme.border);
                break;
            case DASHED:
                ((GradientDrawable) view.getBackground())
                        .setStroke(stroke, theme.border, DASH_DP * density, DASH_GAP_DP * density);
                break;
            default:
                accent(view, theme.text);
        }
    }

    private static void accent(View view, @ColorInt int color) {
        if (view instanceof ImageView) {
            ((ImageView) view).setImageTintList(ColorStateList.valueOf(color));
        } else if (view instanceof TextView) {
            ((TextView) view).setTextColor(color);
        }
    }

    static void mark(View view, Paint role) {
        view.setTag(R.id.w_paint, role);
    }

    /**
     * Tile of a saved channel, a third of the row: icon, "Позвонить" / "Telegram", and the date of
     * the last talk there ("3 дня назад"); no talk there yet — no second line. Only the date:
     * nothing is read from the chats.
     */
    static View channelTile(Context context, ContactChannel channel, @Nullable String when) {
        LinearLayout tile = tileFrame(context, Paint.SURFACE);
        String label =
                channel.getType() == ChannelType.CALL
                        ? context.getString(R.string.channel_action_call)
                        : context.getString(ContactDetailFragment.channelLabel(channel.getType()));
        tile.addView(tileIcon(context, DetailIcons.of(channel.getType())));
        TextView name = tileText(context, label, 13, R.color.primary_text);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tile.addView(name);
        if (when != null) tile.addView(tileText(context, when, 11, R.color.secondary_text));
        tile.setContentDescription(
                when == null
                        ? label + ", " + channel.getHandle()
                        : label + ", " + when + ", " + channel.getHandle());
        return tile;
    }

    /** Last, dashed tile "+ Способ связи". */
    static View addChannelTile(Context context) {
        LinearLayout tile = tileFrame(context, Paint.DASHED);
        tile.addView(tileIcon(context, R.drawable.ic_outline_add));
        TextView label =
                tileText(
                        context,
                        context.getString(R.string.w_card_add_channel_label),
                        13,
                        R.color.primary_text);
        mark(label, Paint.ACCENT);
        tile.addView(label);
        tile.setContentDescription(context.getString(R.string.channel_sheet_title));
        return tile;
    }

    private static LinearLayout tileFrame(Context context, Paint role) {
        LinearLayout tile = new LinearLayout(context);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, TILE_RADIUS_DP));
        tile.setBackground(background);
        tile.setForeground(ripple(context));
        tile.setClickable(true);
        tile.setFocusable(true);
        mark(tile, role);
        GridLayout.LayoutParams params =
                new GridLayout.LayoutParams(
                        GridLayout.spec(GridLayout.UNDEFINED),
                        GridLayout.spec(GridLayout.UNDEFINED, 1f));
        params.width = 0;
        params.height = dp(context, TILE_HEIGHT_DP);
        int gap = dp(context, TILE_GAP_DP);
        params.setMargins(gap, gap, gap, gap);
        tile.setLayoutParams(params);
        return tile;
    }

    /** One centred line of a tile; a long name ends with "…" instead of pushing the tile apart. */
    private static TextView tileText(Context context, String value, int sp, @ColorRes int color) {
        TextView view = text(context, value, sp, color);
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setMaxLines(1);
        view.setEllipsize(android.text.TextUtils.TruncateAt.END);
        int pad = dp(context, TILE_GAP_DP);
        view.setPadding(pad, 0, pad, 0);
        view.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        return view;
    }

    private static ImageView tileIcon(Context context, @DrawableRes int icon) {
        ImageView view = new ImageView(context);
        view.setImageResource(icon);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = dp(context, TILE_ICON_DP);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.bottomMargin = dp(context, 3);
        view.setLayoutParams(params);
        mark(view, Paint.ACCENT);
        return view;
    }

    /** "вчера" / "4 дня назад" / "6 окт." of the newest talk on that channel; null if none. */
    @Nullable
    static String lastTalk(Context context, List<Interaction> history, ChannelType type, long now) {
        if (history == null) return null;
        for (Interaction interaction : history) {
            if (interaction.getChannel() == type) return when(context, interaction, now);
        }
        return null;
    }

    /**
     * Note card: text and, for a dated note, the bell with "Напомню 1 ноября" in the status colour;
     * "⋯" opens edit and delete.
     */
    static LinearLayout noteCard(Context context, Note note) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, NOTE_RADIUS_DP));
        card.setBackground(background);
        mark(card, Paint.SURFACE);
        card.setPaddingRelative(dp(context, 14), dp(context, 12), dp(context, 2), dp(context, 12));
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, CARD_GAP_DP);
        card.setLayoutParams(params);

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = text(context, note.getTitle(), 15, R.color.primary_text);
        title.setLineSpacing(0f, 1.25f);
        texts.addView(title);
        if (note.getNotificationDate() > 0) texts.addView(reminderLine(context, note));
        card.addView(
                texts,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton more = new ImageButton(context);
        more.setTag(MORE_TAG);
        more.setImageResource(R.drawable.ic_more);
        more.setImageTintList(
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.secondary_text)));
        TypedValue ripple = new TypedValue();
        context.getTheme()
                .resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true);
        more.setBackgroundResource(ripple.resourceId);
        more.setContentDescription(context.getString(R.string.note_more, note.getTitle()));
        int size = dp(context, MORE_SIZE_DP);
        card.addView(more, new LinearLayout.LayoutParams(size, size));
        return card;
    }

    /**
     * No notes yet: a dashed card in the status colour with the note icon and "Запиши, о чём
     * спросить в следующий раз"; a tap opens the editor.
     */
    static LinearLayout emptyNote(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, NOTE_RADIUS_DP));
        card.setBackground(background);
        card.setForeground(ripple(context));
        card.setClickable(true);
        card.setFocusable(true);
        mark(card, Paint.DASHED);
        int pad = dp(context, 16);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, CARD_GAP_DP);
        card.setLayoutParams(params);

        ImageView icon = new ImageView(context);
        icon.setImageResource(R.drawable.ic_note);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(context, TILE_ICON_DP), dp(context, TILE_ICON_DP));
        iconParams.setMarginEnd(dp(context, 12));
        mark(icon, Paint.ACCENT);
        card.addView(icon, iconParams);
        card.addView(
                text(
                        context,
                        context.getString(R.string.note_empty_hint),
                        14,
                        R.color.secondary_text),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private static TextView reminderLine(Context context, Note note) {
        long at = note.getNotificationDate();
        String date =
                ruDate(sameYear(at, System.currentTimeMillis()) ? "d MMMM" : "d MMMM yyyy", at);
        TextView line =
                text(
                        context,
                        context.getString(R.string.detail_note_reminder_set, date),
                        13,
                        R.color.primary_text);
        android.graphics.drawable.Drawable bell =
                ContextCompat.getDrawable(context, R.drawable.ic_bell).mutate();
        int size = dp(context, BELL_DP);
        bell.setBounds(0, 0, size, size);
        line.setCompoundDrawablesRelative(bell, null, null, null);
        line.setCompoundDrawablePadding(dp(context, 6));
        line.setPadding(0, dp(context, 6), 0, 0);
        mark(line, Paint.ACCENT);
        return line;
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

    /**
     * Recent talks as "вчера" / "5 дней назад"; older ones as a date, "6 окт." or "6 окт. 2025".
     */
    private static String when(Context context, Interaction interaction, long now) {
        long days = Math.max(0, (now - interaction.getTimestamp()) / DAY_MS);
        if (days <= RECENT_DAYS) return ContactTexts.daysAgo(context, days);
        long at = interaction.getTimestamp();
        return ruDate(sameYear(at, now) ? "d MMM" : "d MMM yyyy", at);
    }

    static boolean sameYear(long a, long b) {
        return ruDate("yyyy", a).equals(ruDate("yyyy", b));
    }

    /**
     * Date in Russian whatever the phone language ("5 октября", "6 окт."): the app speaks only
     * Russian, and {@code DateFormat} follows the device locale ("5 October").
     */
    static String ruDate(String pattern, long at) {
        return new SimpleDateFormat(pattern, RU).format(new Date(at));
    }

    static TextView text(Context context, String value, int sp, @ColorRes int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(ContextCompat.getColor(context, color));
        return view;
    }

    private static android.graphics.drawable.Drawable ripple(Context context) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        return ContextCompat.getDrawable(context, value.resourceId);
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
