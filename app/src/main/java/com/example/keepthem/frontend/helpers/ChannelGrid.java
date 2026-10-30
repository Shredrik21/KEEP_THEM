package com.example.keepthem.frontend.helpers;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.StringRes;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.frontend.contact_detail.DetailIcons;

import java.util.List;

/**
 * Grid of a contact's ways to get in touch (redesign W): three tiles a row, wrapping; each tile is
 * an icon in the contact's status colour and a 13sp label, the last one is the dashed "+ Способ
 * связи" in the same colour (brand cyan dropped 2026-10-30). Kept as one component
 * because the user will revisit it; replace this class to change the grid everywhere.
 *
 * <p>The container is a vertical {@link LinearLayout}; rows are rebuilt on every bind.
 */
public final class ChannelGrid {
    public static final int COLUMNS = 3;

    /** Tile taps. */
    public interface Listener {
        void onOpen(ContactChannel channel);

        void onAdd();
    }

    private ChannelGrid() {}

    public static void bind(
            LinearLayout grid,
            List<ContactChannel> channels,
            @ColorInt int accent,
            Listener listener) {
        grid.removeAllViews();
        Context context = grid.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        int gap = context.getResources().getDimensionPixelSize(R.dimen.channel_grid_gap);
        int tiles = channels.size() + 1;
        LinearLayout row = null;
        for (int i = 0; i < tiles; i++) {
            if (i % COLUMNS == 0) {
                row = newRow(grid, i == 0 ? 0 : gap);
            }
            boolean add = i == channels.size();
            View tile =
                    inflater.inflate(
                            add ? R.layout.item_channel_tile_add : R.layout.item_channel_tile,
                            row,
                            false);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) tile.getLayoutParams();
            params.setMarginStart(i % COLUMNS == 0 ? 0 : gap);
            row.addView(tile, params);
            if (add) {
                tint(tile, accent);
                tile.setOnClickListener(v -> listener.onAdd());
            } else {
                ContactChannel channel = channels.get(i);
                ImageView icon = tile.findViewById(R.id.channel_tile_icon);
                icon.setImageResource(DetailIcons.of(channel.getType()));
                icon.setImageTintList(ColorStateList.valueOf(accent));
                ((TextView) tile.findViewById(R.id.channel_tile_label))
                        .setText(label(channel.getType()));
                tile.setOnClickListener(v -> listener.onOpen(channel));
            }
        }
        fillLastRow(row, tiles, gap, context);
    }

    /** The add tile: its "+" and label take the accent. */
    private static void tint(View tile, @ColorInt int accent) {
        ViewGroup group = (ViewGroup) tile;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView) {
                ((ImageView) child).setImageTintList(ColorStateList.valueOf(accent));
            } else if (child instanceof TextView) {
                ((TextView) child).setTextColor(accent);
            }
        }
    }

    /** Tile label: "Позвонить", "Telegram", "ВКонтакте", "Встреча". */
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

    private static LinearLayout newRow(LinearLayout grid, int topMargin) {
        LinearLayout row = new LinearLayout(grid.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMargin;
        grid.addView(row, params);
        return row;
    }

    /** Empty cells keep the last row in three equal columns. */
    private static void fillLastRow(LinearLayout row, int tiles, int gap, Context context) {
        int rest = (COLUMNS - tiles % COLUMNS) % COLUMNS;
        for (int i = 0; i < rest; i++) {
            View empty = new View(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 1, 1f);
            params.setMarginStart(gap);
            row.addView(empty, params);
        }
    }
}
