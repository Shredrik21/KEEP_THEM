package com.example.keepthem.frontend.activity_contacts;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;

public class ContactAdapter extends ListAdapter<ContactListItem, ContactAdapter.ContactViewHolder> {

    private static final DiffUtil.ItemCallback<ContactListItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull ContactListItem oldItem, @NonNull ContactListItem newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull ContactListItem oldItem, @NonNull ContactListItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    /** Row tap; the contacts page opens the contact screen. */
    public interface OnContactClick {
        void onClick(ContactListItem contact);
    }

    private final OnContactClick onClick;

    public ContactAdapter(OnContactClick onClick) {
        super(DIFF_CALLBACK);
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view =
                LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.contact_item, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        ContactListItem item = getItem(position);
        holder.bind(item);
        holder.itemView.setOnClickListener(v -> onClick.onClick(item));
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTextView;
        private final TextView statusTextView;
        private final View statusAccentView;
        private final TextView avatarView;
        private final ViewGroup scaleView;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.contact_name);
            statusTextView = itemView.findViewById(R.id.contact_status_text);
            statusAccentView = itemView.findViewById(R.id.contact_status_accent);
            avatarView = itemView.findViewById(R.id.contact_avatar);
            scaleView = itemView.findViewById(R.id.contact_scale);
        }

        public void bind(ContactListItem contact) {
            nameTextView.setText(contact.getName());
            statusTextView.setText(
                    itemView.getContext()
                            .getString(
                                    R.string.detail_status_format,
                                    itemView.getContext()
                                            .getString(statusLabel(contact.getStatus())),
                                    contact.getDaysLeft()));
            int color = colorOf(contact.getStatus());
            statusAccentView.setBackgroundColor(color);
            avatarView.setText(initial(contact.getName()));
            avatarView.setBackgroundTintList(ColorStateList.valueOf(color));
            paintScale(contact.getStatus());
        }

        /** Lights the segment of the current status in its colour; the others stay inactive. */
        private void paintScale(ConnectionStatus current) {
            ConnectionStatus[] scale = ConnectionStatus.values();
            int inactive = ContextCompat.getColor(itemView.getContext(), R.color.inactive_gray);
            for (int i = 0; i < scaleView.getChildCount() && i < scale.length; i++) {
                int tint = scale[i] == current ? colorOf(scale[i]) : inactive;
                scaleView.getChildAt(i).setBackgroundTintList(ColorStateList.valueOf(tint));
            }
        }

        private int colorOf(ConnectionStatus status) {
            return ContextCompat.getColor(
                    itemView.getContext(), ConnectionStatusColorHelper.of(status));
        }

        private static String initial(String name) {
            String trimmed = name == null ? "" : name.trim();
            if (trimmed.isEmpty()) return "?";
            return new String(Character.toChars(trimmed.codePointAt(0))).toUpperCase();
        }

        private static int statusLabel(ConnectionStatus status) {
            switch (status) {
                case HOT:
                    return R.string.status_hot;
                case WARM:
                    return R.string.status_warm;
                case CHILLY:
                    return R.string.status_chilly;
                default:
                    return R.string.status_cold;
            }
        }
    }
}
