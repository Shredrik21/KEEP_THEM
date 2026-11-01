package com.example.keepthem.frontend.helpers;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.frontend.contact_detail.DetailIcons;

import java.util.ArrayList;
import java.util.List;

/**
 * A contact's ways to get in touch on Home's card A (spec motion-home-contacts, developer
 * 2026-11-01): round 52dp buttons on {@code surface_field} left of "Мы пообщались", 10dp apart, the
 * icon in the contact's status colour, spoken by its name. None → no buttons ("Мы пообщались" takes
 * the whole row); one or two → each; three or more → the most used one and "⋯", which lists them
 * all, so the main button never gets narrower than about 60% of the row. Ways are added on the
 * person's card, not here. Kept as one component because the user will revisit it.
 */
public final class ChannelGrid {
    /** More ways than this and the row shows one of them and "⋯". */
    public static final int MAX_SHOWN = 2;

    private static final int SIZE_DP = 52;
    private static final int GAP_DP = 10;
    private static final int ICON_PADDING_DP = 16;

    /** A way was tapped. */
    public interface Listener {
        void onOpen(ContactChannel channel);
    }

    private ChannelGrid() {}

    /**
     * Rebuilds {@code row} (a horizontal LinearLayout) for {@code channels}; {@code favourite} is
     * the way shown when there are more than {@link #MAX_SHOWN}.
     */
    public static void bind(
            LinearLayout row,
            List<ContactChannel> channels,
            @Nullable ContactChannel favourite,
            @ColorInt int accent,
            Listener listener) {
        row.removeAllViews();
        row.setVisibility(channels.isEmpty() ? View.GONE : View.VISIBLE);
        if (channels.size() <= MAX_SHOWN) {
            for (ContactChannel channel : channels) {
                addButton(
                        row,
                        DetailIcons.of(channel.getType()),
                        label(channel.getType()),
                        accent,
                        v -> listener.onOpen(channel));
            }
            return;
        }
        ContactChannel shown = favourite != null ? favourite : channels.get(0);
        addButton(
                row,
                DetailIcons.of(shown.getType()),
                label(shown.getType()),
                accent,
                v -> listener.onOpen(shown));
        addButton(
                row,
                R.drawable.ic_more,
                R.string.w_channels_all,
                accent,
                v -> ActionMenu.show(v, menu(channels, listener)));
    }

    private static ActionMenu.Item[] menu(List<ContactChannel> channels, Listener listener) {
        List<ActionMenu.Item> items = new ArrayList<>();
        for (ContactChannel channel : channels) {
            items.add(
                    ActionMenu.item(
                            DetailIcons.of(channel.getType()),
                            label(channel.getType()),
                            () -> listener.onOpen(channel)));
        }
        return items.toArray(new ActionMenu.Item[0]);
    }

    private static void addButton(
            LinearLayout row,
            @DrawableRes int icon,
            @StringRes int label,
            @ColorInt int accent,
            View.OnClickListener onClick) {
        Context context = row.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(SIZE_DP * density);
        int padding = Math.round(ICON_PADDING_DP * density);
        ImageButton button = new ImageButton(context);
        button.setBackgroundResource(R.drawable.channel_round_button);
        button.setImageResource(icon);
        button.setImageTintList(ColorStateList.valueOf(accent));
        button.setScaleType(ImageButton.ScaleType.FIT_CENTER);
        button.setPadding(padding, padding, padding, padding);
        button.setContentDescription(context.getString(label));
        button.setOnClickListener(onClick);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.setMarginEnd(Math.round(GAP_DP * density));
        row.addView(button, params);
    }

    /** Button name: "Позвонить", "Telegram", "ВКонтакте", "Встреча". */
    @StringRes
    public static int label(ChannelType type) {
        switch (type) {
            case CALL:
                return R.string.channel_action_call;
            case TELEGRAM:
                return R.string.channel_telegram;
            case VK:
                return R.string.w_channel_vk;
            default:
                return R.string.channel_meet;
        }
    }
}
