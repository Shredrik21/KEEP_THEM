package com.example.keepthem.frontend.contact_detail;

import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.frontend.helpers.DaysUnitWatcher;
import com.example.keepthem.frontend.helpers.Sheets;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * "Изменить контакт" in a W bottom sheet (verdict E, item 6; {@link Sheets} look 2026-10-30): the
 * name field gets the focus with the cursor at the end, the keyboard opens with the sheet.
 */
final class EditContactSheet {

    interface Listener {
        /** Save the typed values; call {@code close} once they are saved. */
        void onSave(String name, String days, Runnable close);

        void onDelete();
    }

    private EditContactSheet() {}

    static void show(Context context, Contact contact, Listener listener) {
        BottomSheetDialog dialog = Sheets.open(context, R.layout.sheet_edit_contact, true);
        View root = dialog.findViewById(R.id.edit_root);

        EditText name = root.findViewById(R.id.edit_name);
        EditText days = root.findViewById(R.id.edit_days);
        TextView unit = root.findViewById(R.id.edit_days_unit);
        days.addTextChangedListener(new DaysUnitWatcher(unit));
        name.setText(contact.getName());
        days.setText(String.valueOf(contact.getThresholdDays()));
        name.setSelection(name.length());
        name.requestFocus();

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
