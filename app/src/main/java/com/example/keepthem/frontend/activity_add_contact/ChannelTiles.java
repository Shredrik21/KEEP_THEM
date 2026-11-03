package com.example.keepthem.frontend.activity_add_contact;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Channel tiles of the add sheet v6: Телефон · Telegram · Другое. A tile opens its field right
 * under the row (framed in the channel colour, its own hint, a phone keyboard for the phone) with
 * "Готово"; no separate sheet. A filled tile takes the channel colour, a soft glow and a corner
 * dot. "Другое" lists ВКонтакте; once picked it takes the place of "Другое" and opens its field.
 */
final class ChannelTiles {
    private static final long FOCUS_DELAY_MS = 120L;
    private static final float GLOW_DP = 10f;
    private static final float RADIUS_DP = 14f;
    private static final float DASH_DP = 4f;
    private static final float DASH_GAP_DP = 3f;
    private static final int RIPPLE = 0x26FF8A00;

    private final Context context;
    private final float density;
    private final Map<ChannelType, View> tiles = new EnumMap<>(ChannelType.class);
    private final Map<ChannelType, String> handles = new EnumMap<>(ChannelType.class);
    private final View more;
    private final View morePanel;
    private final View handlePanel;
    private final EditText input;
    @Nullable private ChannelType current;

    ChannelTiles(View root) {
        context = root.getContext();
        density = context.getResources().getDisplayMetrics().density;
        tiles.put(ChannelType.CALL, root.findViewById(R.id.channel_tile_call));
        tiles.put(ChannelType.TELEGRAM, root.findViewById(R.id.channel_tile_telegram));
        tiles.put(ChannelType.VK, root.findViewById(R.id.channel_tile_vk));
        more = root.findViewById(R.id.channel_tile_more);
        morePanel = root.findViewById(R.id.channel_more_panel);
        handlePanel = root.findViewById(R.id.channel_handle_panel);
        input = root.findViewById(R.id.channel_handle_input);

        for (Map.Entry<ChannelType, View> tile : tiles.entrySet()) {
            ChannelType type = tile.getKey();
            setUp(tile.getValue(), iconOf(type), labelOf(type));
            tile.getValue().setOnClickListener(v -> open(type));
        }
        setUp(more, R.drawable.ic_more, R.string.add_contact_channel_other);
        more.setContentDescription(context.getString(R.string.add_contact_more_channels));
        more.setOnClickListener(v -> setMoreOpen(!Reveal.isOpen(morePanel)));
        root.findViewById(R.id.channel_pick_vk).setOnClickListener(v -> pickVk());
        root.findViewById(R.id.channel_handle_done).setOnClickListener(v -> close());
        input.setOnEditorActionListener(
                (v, action, event) -> {
                    if (action != EditorInfo.IME_ACTION_DONE) return false;
                    close();
                    return true;
                });
        render();
    }

    /** Handles typed so far, the open field included. */
    Map<ChannelType, String> handles() {
        keepTyped();
        return new EnumMap<>(handles);
    }

    void restore(Map<ChannelType, String> saved) {
        handles.putAll(saved);
        render();
    }

    /** Phone book: puts the number into "Телефон". */
    void setPhone(String number) {
        if (current == ChannelType.CALL) input.setText(number);
        handles.put(ChannelType.CALL, number);
        render();
    }

    private void open(ChannelType type) {
        if (type == current) {
            close();
            return;
        }
        keepTyped();
        if (Reveal.isOpen(morePanel)) setMoreOpen(false);
        current = type;
        input.setHint(hintOf(type));
        input.setInputType(
                type == ChannelType.CALL
                        ? InputType.TYPE_CLASS_PHONE
                        : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        String handle = handles.get(type);
        input.setText(handle == null ? "" : handle);
        input.setSelection(input.length());
        handlePanel.setBackground(frame(colorOf(type), false, R.color.surface_field));
        Reveal.toggle(handlePanel, true, Reveal.FIELD_MS);
        render();
        input.postDelayed(
                () -> {
                    if (current != type) return;
                    input.requestFocus();
                    keyboard().showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                },
                FOCUS_DELAY_MS);
    }

    private void close() {
        keepTyped();
        current = null;
        keyboard().hideSoftInputFromWindow(input.getWindowToken(), 0);
        input.clearFocus();
        Reveal.toggle(handlePanel, false, Reveal.FIELD_MS);
        render();
    }

    private void keepTyped() {
        if (current == null) return;
        String typed = input.getText().toString().trim();
        if (typed.isEmpty()) handles.remove(current);
        else handles.put(current, typed);
    }

    private void setMoreOpen(boolean open) {
        if (open && current != null) close();
        Reveal.toggle(morePanel, open, Reveal.PANEL_MS);
        paintMore(open);
    }

    private void pickVk() {
        setMoreOpen(false);
        tiles.get(ChannelType.VK).setVisibility(View.VISIBLE);
        more.setVisibility(View.GONE);
        open(ChannelType.VK);
    }

    private void render() {
        if (handles.containsKey(ChannelType.VK) || current == ChannelType.VK) {
            tiles.get(ChannelType.VK).setVisibility(View.VISIBLE);
            more.setVisibility(View.GONE);
        }
        for (Map.Entry<ChannelType, View> tile : tiles.entrySet()) {
            paint(tile.getKey(), tile.getValue());
        }
        if (more.getVisibility() == View.VISIBLE) paintMore(Reveal.isOpen(morePanel));
    }

    private void paint(ChannelType type, View tile) {
        boolean filled = handles.containsKey(type);
        boolean active = type == current;
        int color = ContextCompat.getColor(context, colorOf(type));
        tile.setBackground(
                frame(filled || active ? colorOf(type) : R.color.border_strong, false, 0));
        ImageView icon = tile.findViewById(R.id.channel_tile_icon);
        icon.setImageTintList(
                ColorStateList.valueOf(
                        filled ? color : ContextCompat.getColor(context, R.color.icon_secondary)));
        ((TextView) tile.findViewById(R.id.channel_tile_label))
                .setTextColor(
                        ContextCompat.getColor(
                                context, filled ? R.color.primary_text : R.color.secondary_text));
        View dot = tile.findViewById(R.id.channel_tile_dot);
        dot.setVisibility(filled ? View.VISIBLE : View.GONE);
        dot.setBackgroundTintList(ColorStateList.valueOf(color));
        // The glow is a shadow of the tile's outline in the channel colour.
        tile.setElevation(filled ? GLOW_DP * density : 0f);
        tile.setOutlineSpotShadowColor(color);
        tile.setOutlineAmbientShadowColor(color);
        String label = context.getString(labelOf(type));
        tile.setContentDescription(filled ? label + ", " + handles.get(type) : label);
    }

    private void paintMore(boolean open) {
        more.setBackground(frame(open ? R.color.hot_orange : R.color.border_strong, true, 0));
    }

    private static void setUp(View tile, @DrawableRes int icon, @StringRes int label) {
        ((ImageView) tile.findViewById(R.id.channel_tile_icon)).setImageResource(icon);
        ((TextView) tile.findViewById(R.id.channel_tile_label)).setText(label);
    }

    /**
     * Radius 14 frame in {@code stroke}; on {@code fill}, or on channel_tile_surface in a warm
     * ripple when {@code fill} is 0 (tiles).
     */
    private Drawable frame(@ColorRes int stroke, boolean dashed, @ColorRes int fill) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(RADIUS_DP * density);
        shape.setColor(
                ContextCompat.getColor(context, fill == 0 ? R.color.channel_tile_surface : fill));
        int color = ContextCompat.getColor(context, stroke);
        int width = Math.round(density);
        if (dashed) shape.setStroke(width, color, DASH_DP * density, DASH_GAP_DP * density);
        else shape.setStroke(width, color);
        if (fill != 0) return shape;
        return new RippleDrawable(ColorStateList.valueOf(RIPPLE), shape, null);
    }

    private InputMethodManager keyboard() {
        return context.getSystemService(InputMethodManager.class);
    }

    @ColorRes
    private static int colorOf(ChannelType type) {
        switch (type) {
            case TELEGRAM:
                return R.color.telegram_blue;
            case VK:
                return R.color.vk_blue;
            default:
                return R.color.hot_orange;
        }
    }

    @DrawableRes
    private static int iconOf(ChannelType type) {
        switch (type) {
            case TELEGRAM:
                return R.drawable.ic_channel_telegram;
            case VK:
                return R.drawable.ic_channel_vk;
            default:
                return R.drawable.ic_channel_call;
        }
    }

    @StringRes
    private static int labelOf(ChannelType type) {
        switch (type) {
            case TELEGRAM:
                return R.string.channel_telegram;
            case VK:
                return R.string.w_channel_vk;
            default:
                return R.string.add_contact_channel_phone;
        }
    }

    @StringRes
    private static int hintOf(ChannelType type) {
        switch (type) {
            case TELEGRAM:
                return R.string.add_contact_hint_telegram;
            case VK:
                return R.string.add_contact_hint_vk;
            default:
                return R.string.add_contact_hint_phone;
        }
    }
}
