package com.example.keepthem.frontend.helpers;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.StringRes;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.frontend.contact_detail.DetailIcons;

import java.util.List;

/**
 * A contact's ways to get in touch on Home's portrait card (spec motion-home-contacts, item 2): 48dp
 * squares, radius 16dp, with the icon in the contact's status colour and a 12sp label under it, in
 * a row that wraps. With no way yet, one dashed 44dp row the width of the card, "+ Добавить способ
 * связи", stands instead of a lone tile. Kept as one component because the user will revisit it;
 * replace this class to change the grid everywhere.
 *
 * <p>The container is a flow layout (a ChipGroup); tiles are rebuilt on every bind.
 */
public final class ChannelGrid {

    /** Tile taps. */
    public interface Listener {
        void onOpen(ContactChannel channel);

        void onAdd();
    }

    private ChannelGrid() {}

    public static void bind(
            ViewGroup grid, List<ContactChannel> channels, @ColorInt int accent, Listener listener) {
        grid.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(grid.getContext());
        if (channels.isEmpty()) {
            View add = inflater.inflate(R.layout.item_channel_tile_add, grid, false);
            add.setOnClickListener(v -> listener.onAdd());
            grid.addView(add);
            return;
        }
        for (ContactChannel channel : channels) {
            View tile = inflater.inflate(R.layout.item_channel_tile, grid, false);
            ImageView icon = tile.findViewById(R.id.channel_tile_icon);
            icon.setImageResource(DetailIcons.of(channel.getType()));
            icon.setImageTintList(ColorStateList.valueOf(accent));
            TextView label = tile.findViewById(R.id.channel_tile_label);
            label.setText(label(channel.getType()));
            tile.setContentDescription(label.getText());
            tile.setOnClickListener(v -> listener.onOpen(channel));
            grid.addView(tile);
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
}
