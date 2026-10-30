package com.example.keepthem.frontend.helpers;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

/**
 * Menu of the "⋮" / "⋯" buttons in the W look instead of the plain {@code PopupMenu}: a card on the
 * large card surface with a soft border, 52dp rows with an icon, the destructive row in danger_text
 * below a divider. It grows from the corner of the button it belongs to.
 */
public final class ActionMenu {
    private static final int WIDTH_DP = 216;
    private static final int ROW_DP = 52;
    private static final int ICON_DP = 20;
    private static final int ELEVATION_DP = 16;

    /** One row: icon, label, what it does; a danger row is painted red and goes last. */
    public static final class Item {
        final int icon;
        final int label;
        final boolean danger;
        final Runnable action;

        private Item(int icon, int label, boolean danger, Runnable action) {
            this.icon = icon;
            this.label = label;
            this.danger = danger;
            this.action = action;
        }
    }

    private ActionMenu() {}

    public static Item item(@DrawableRes int icon, @StringRes int label, Runnable action) {
        return new Item(icon, label, false, action);
    }

    public static Item danger(@DrawableRes int icon, @StringRes int label, Runnable action) {
        return new Item(icon, label, true, action);
    }

    /** Opens the menu under {@code anchor}, its right edge on the anchor's right edge. */
    public static void show(View anchor, Item... items) {
        Context context = anchor.getContext();
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.w_menu_background);
        card.setClipToOutline(true);
        int pad = dp(context, 6);
        card.setPadding(0, pad, 0, pad);

        PopupWindow popup =
                new PopupWindow(
                        card, dp(context, WIDTH_DP), ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setElevation(dp(context, ELEVATION_DP));
        popup.setAnimationStyle(R.style.Animation_KeepThem_Menu);
        for (Item item : items) {
            if (item.danger && card.getChildCount() > 0) card.addView(divider(context));
            card.addView(
                    row(
                            context,
                            item,
                            () -> {
                                popup.dismiss();
                                item.action.run();
                            }));
        }
        popup.showAsDropDown(anchor, 0, -dp(context, 4), Gravity.END);
    }

    private static View row(Context context, Item item, Runnable onClick) {
        int color =
                ContextCompat.getColor(
                        context, item.danger ? R.color.danger_text : R.color.primary_text);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(context, 16), 0, dp(context, 16), 0);
        TypedValue ripple = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
        row.setBackgroundResource(ripple.resourceId);
        row.setOnClickListener(v -> onClick.run());
        row.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(context, ROW_DP)));

        ImageView icon = new ImageView(context);
        icon.setImageResource(item.icon);
        icon.setImageTintList(
                ColorStateList.valueOf(
                        item.danger
                                ? color
                                : ContextCompat.getColor(context, R.color.icon_secondary)));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(context, ICON_DP), dp(context, ICON_DP));
        iconParams.setMarginEnd(dp(context, 14));
        row.addView(icon, iconParams);

        TextView label = new TextView(context);
        label.setText(item.label);
        label.setTextColor(color);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(label);
        return row;
    }

    private static View divider(Context context) {
        View line = new View(context);
        line.setBackgroundColor(ContextCompat.getColor(context, R.color.border_soft));
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.setMargins(0, dp(context, 4), 0, dp(context, 4));
        line.setLayoutParams(params);
        return line;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
