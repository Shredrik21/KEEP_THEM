package com.example.keepthem.frontend.contact_detail;

import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.frontend.helpers.Sheets;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * "+ канал" on the contact screen (verdict C, item 13): a W bottom sheet with the missing channels;
 * a picked channel asks for its number or nick, "Встреча" is saved right away (its handle is the
 * label: a channel handle must not be blank). {@link #edit} opens the same sheet on the input to
 * change a saved channel's handle.
 */
public final class AddChannelSheet {

    /** A channel was picked and, if it needs one, its handle typed. */
    public interface Listener {
        void onAdd(ChannelType type, String handle);
    }

    private AddChannelSheet() {}

    static void show(Context context, Set<ChannelType> missing, Listener listener) {
        BottomSheetDialog dialog = Sheets.open(context, R.layout.sheet_add_channel, false);
        View root = dialog.findViewById(R.id.channel_root);

        Map<ChannelType, Integer> options = new EnumMap<>(ChannelType.class);
        options.put(ChannelType.CALL, R.id.channel_option_call);
        options.put(ChannelType.TELEGRAM, R.id.channel_option_telegram);
        options.put(ChannelType.VK, R.id.channel_option_vk);
        options.put(ChannelType.MEET, R.id.channel_option_meet);

        ChannelType[] picked = new ChannelType[1];
        for (Map.Entry<ChannelType, Integer> option : options.entrySet()) {
            View view = root.findViewById(option.getValue());
            view.setVisibility(missing.contains(option.getKey()) ? View.VISIBLE : View.GONE);
            view.setOnClickListener(
                    v -> {
                        if (option.getKey() == ChannelType.MEET) {
                            listener.onAdd(
                                    ChannelType.MEET, context.getString(R.string.channel_meet));
                            dialog.dismiss();
                            return;
                        }
                        picked[0] = option.getKey();
                        showInput(root, option.getKey(), "");
                    });
        }
        onSave(context, dialog, root, picked, false, listener);
        dialog.show();
    }

    /** Change the number / nick of a saved channel: the sheet opens on the input, filled in. */
    static void edit(Context context, ChannelType type, String handle, Listener listener) {
        edit(context, type, handle, false, listener);
    }

    /**
     * Same, for the add-contact form: with {@code emptyRemoves} a cleared field is saved as "" and
     * the form drops that channel.
     */
    public static void edit(
            Context context,
            ChannelType type,
            String handle,
            boolean emptyRemoves,
            Listener listener) {
        BottomSheetDialog dialog = Sheets.open(context, R.layout.sheet_add_channel, true);
        View root = dialog.findViewById(R.id.channel_root);
        ChannelType[] picked = {type};
        showInput(root, type, handle);
        onSave(context, dialog, root, picked, emptyRemoves, listener);
        dialog.show();
    }

    private static void showInput(View root, ChannelType type, String handle) {
        ((TextView) root.findViewById(R.id.channel_sheet_title))
                .setText(ContactDetailFragment.channelLabel(type));
        root.findViewById(R.id.channel_options).setVisibility(View.GONE);
        root.findViewById(R.id.channel_input).setVisibility(View.VISIBLE);
        EditText field = root.findViewById(R.id.channel_handle);
        field.setInputType(
                type == ChannelType.CALL ? InputType.TYPE_CLASS_PHONE : InputType.TYPE_CLASS_TEXT);
        field.setText(handle);
        field.setSelection(field.length());
        field.requestFocus();
    }

    private static void onSave(
            Context context,
            BottomSheetDialog dialog,
            View root,
            ChannelType[] picked,
            boolean emptyRemoves,
            Listener listener) {
        EditText handle = root.findViewById(R.id.channel_handle);
        root.findViewById(R.id.channel_save)
                .setOnClickListener(
                        v -> {
                            String text = handle.getText().toString().trim();
                            if (picked[0] == null || (text.isEmpty() && !emptyRemoves)) {
                                handle.setError(context.getString(R.string.channel_handle_empty));
                                return;
                            }
                            listener.onAdd(picked[0], text);
                            dialog.dismiss();
                        });
    }
}
