package com.example.keepthem.frontend.contact_detail;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * "+ канал" on the contact screen (verdict C, item 13): a bottom sheet in the app's style with the
 * missing channels; a picked channel asks for its number or nick, "Встреча" is saved right away
 * (its handle is the label: a channel handle must not be blank).
 */
final class AddChannelSheet {

    /** A channel was picked and, if it needs one, its handle typed. */
    interface Listener {
        void onAdd(ChannelType type, String handle);
    }

    private AddChannelSheet() {}

    static void show(Context context, Set<ChannelType> missing, Listener listener) {
        BottomSheetDialog dialog =
                new BottomSheetDialog(context, R.style.ThemeOverlay_KEEPTHEM_AddContactSheet);
        View root = LayoutInflater.from(context).inflate(R.layout.sheet_add_channel, null);
        dialog.setContentView(root);

        Map<ChannelType, Integer> options = new EnumMap<>(ChannelType.class);
        options.put(ChannelType.CALL, R.id.channel_option_call);
        options.put(ChannelType.TELEGRAM, R.id.channel_option_telegram);
        options.put(ChannelType.VK, R.id.channel_option_vk);
        options.put(ChannelType.MEET, R.id.channel_option_meet);

        View input = root.findViewById(R.id.channel_input);
        EditText handle = root.findViewById(R.id.channel_handle);
        TextView title = root.findViewById(R.id.channel_sheet_title);
        ChannelType[] picked = new ChannelType[1];
        for (Map.Entry<ChannelType, Integer> option : options.entrySet()) {
            View view = root.findViewById(option.getValue());
            view.setVisibility(missing.contains(option.getKey()) ? View.VISIBLE : View.GONE);
            view.setOnClickListener(
                    v -> {
                        if (option.getKey() == ChannelType.MEET) {
                            listener.onAdd(ChannelType.MEET, context.getString(R.string.channel_meet));
                            dialog.dismiss();
                            return;
                        }
                        picked[0] = option.getKey();
                        title.setText(ContactDetailFragment.channelLabel(option.getKey()));
                        root.findViewById(R.id.channel_options).setVisibility(View.GONE);
                        input.setVisibility(View.VISIBLE);
                        handle.requestFocus();
                    });
        }
        root.findViewById(R.id.channel_save)
                .setOnClickListener(
                        v -> {
                            String text = handle.getText().toString().trim();
                            if (picked[0] == null || text.isEmpty()) {
                                handle.setError(context.getString(R.string.channel_handle_empty));
                                return;
                            }
                            listener.onAdd(picked[0], text);
                            dialog.dismiss();
                        });
        dialog.show();
    }
}
