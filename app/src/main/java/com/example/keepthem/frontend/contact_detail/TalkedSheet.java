package com.example.keepthem.frontend.contact_detail;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * "Поговорили?" (spec, screen 5): asked when the user comes back from a channel tile of the contact
 * card. It only asks; the talk is logged by "Да, поговорили". The call length is not read (no
 * call-log permission), so the line under the name is "Звонок · только что".
 */
final class TalkedSheet {
    /** Back sooner than this: the app was barely opened, so there was no talk. */
    static final long MIN_AWAY_MS = 10_000L;

    /** Back later than this: the trip is too old to ask about. */
    static final long MAX_AWAY_MS = 2L * 60L * 60L * 1000L;

    private static final int BLUR_DP = 3;

    private TalkedSheet() {}

    static boolean shouldAsk(long openedAt, long now) {
        long away = now - openedAt;
        return away >= MIN_AWAY_MS && away <= MAX_AWAY_MS;
    }

    static void show(
            Context context,
            String name,
            ConnectionStatus status,
            long daysSilent,
            int limitDays,
            ChannelType channel,
            Runnable onYes) {
        BottomSheetDialog dialog =
                new BottomSheetDialog(context, R.style.ThemeOverlay_KeepThem_TalkedSheet);
        View root = LayoutInflater.from(context).inflate(R.layout.sheet_talked, null);
        dialog.setContentView(root);
        BottomSheetBehavior<?> behavior = dialog.getBehavior();
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        behavior.setSkipCollapsed(true);
        blurBehind(dialog.getWindow(), context);

        StatusRingView ring = root.findViewById(R.id.talked_ring);
        ring.setInitial(name);
        ring.setStatus(status, daysSilent, limitDays);
        ((TextView) root.findViewById(R.id.talked_title))
                .setText(context.getString(R.string.w_talked_title, name));
        ((TextView) root.findViewById(R.id.talked_when))
                .setText(
                        context.getString(
                                R.string.w_talked_when,
                                context.getString(ContactDetailFragment.channelLabel(channel))));
        root.findViewById(R.id.talked_yes)
                .setOnClickListener(
                        v -> {
                            dialog.dismiss();
                            onYes.run();
                        });
        root.findViewById(R.id.talked_no).setOnClickListener(v -> dialog.dismiss());
        root.findViewById(R.id.talked_later).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    /** Blur of the card behind the dim (Android 12+, when the device allows it). */
    private static void blurBehind(Window window, Context context) {
        if (window == null) return;
        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        WindowManager.LayoutParams params = window.getAttributes();
        params.setBlurBehindRadius(
                Math.round(BLUR_DP * context.getResources().getDisplayMetrics().density));
        window.setAttributes(params);
    }
}
