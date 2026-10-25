package com.example.keepthem.frontend.contact_detail;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.frontend.helpers.DaysUnitWatcher;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/** "Изменить контакт" in a bottom sheet in the app's style (verdict E, item 6). */
final class EditContactSheet {

    interface Listener {
        /** Save the typed values; call {@code close} once they are saved. */
        void onSave(String name, String days, Runnable close);

        void onDelete();
    }

    private EditContactSheet() {}

    static void show(Context context, Contact contact, Listener listener) {
        BottomSheetDialog dialog =
                new BottomSheetDialog(context, R.style.ThemeOverlay_KEEPTHEM_AddContactSheet);
        View root = LayoutInflater.from(context).inflate(R.layout.sheet_edit_contact, null);
        dialog.setContentView(root);
        BottomSheetBehavior<?> behavior = dialog.getBehavior();
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        behavior.setSkipCollapsed(true);

        EditText name = root.findViewById(R.id.edit_name);
        EditText days = root.findViewById(R.id.edit_days);
        TextView unit = root.findViewById(R.id.edit_days_unit);
        days.addTextChangedListener(new DaysUnitWatcher(unit));
        name.setText(contact.getName());
        days.setText(String.valueOf(contact.getThresholdDays()));

        root.findViewById(R.id.edit_save)
                .setOnClickListener(
                        v ->
                                listener.onSave(
                                        name.getText().toString().trim(),
                                        days.getText().toString().trim(),
                                        dialog::dismiss));
        root.findViewById(R.id.edit_delete)
                .setOnClickListener(
                        v -> {
                            dialog.dismiss();
                            listener.onDelete();
                        });
        dialog.show();
    }
}
