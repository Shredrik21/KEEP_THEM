package com.example.keepthem.frontend.helpers;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.LayoutRes;

import com.example.keepthem.R;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * One look for every W bottom sheet ("Поговорили?", note, edit, confirm): sheet surface, 24dp top
 * corners, the scale handle, 78% dim with a light blur of the screen behind; opened fully.
 */
public final class Sheets {
    private static final int BLUR_DP = 3;

    private Sheets() {}

    /**
     * Inflates {@code layout} into an expanded sheet; {@code typing} keeps it above the keyboard.
     */
    public static BottomSheetDialog open(Context context, @LayoutRes int layout, boolean typing) {
        BottomSheetDialog dialog =
                new BottomSheetDialog(
                        context,
                        typing
                                ? R.style.ThemeOverlay_KeepThem_InputSheet
                                : R.style.ThemeOverlay_KeepThem_TalkedSheet);
        View root = LayoutInflater.from(context).inflate(layout, null);
        dialog.setContentView(root);
        BottomSheetBehavior<?> behavior = dialog.getBehavior();
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        behavior.setSkipCollapsed(true);
        blurBehind(dialog.getWindow(), context);
        return dialog;
    }

    /**
     * "Удалить …?" in a sheet: title, what is lost, "Отмена" and the red action. {@code onConfirm}
     * runs after the sheet is closed.
     */
    public static void confirm(
            Context context,
            CharSequence title,
            CharSequence message,
            CharSequence action,
            Runnable onConfirm) {
        BottomSheetDialog dialog = open(context, R.layout.sheet_confirm, false);
        ((TextView) dialog.findViewById(R.id.confirm_title)).setText(title);
        TextView body = dialog.findViewById(R.id.confirm_message);
        body.setText(message);
        body.setVisibility(message.length() == 0 ? View.GONE : View.VISIBLE);
        TextView yes = dialog.findViewById(R.id.confirm_yes);
        yes.setText(action);
        yes.setOnClickListener(
                v -> {
                    dialog.dismiss();
                    onConfirm.run();
                });
        dialog.findViewById(R.id.confirm_no).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    /** Blur of the screen behind the dim (Android 12+, when the device allows it). */
    public static void blurBehind(Window window, Context context) {
        if (window == null) return;
        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        WindowManager.LayoutParams params = window.getAttributes();
        params.setBlurBehindRadius(
                Math.round(BLUR_DP * context.getResources().getDisplayMetrics().density));
        window.setAttributes(params);
    }
}
