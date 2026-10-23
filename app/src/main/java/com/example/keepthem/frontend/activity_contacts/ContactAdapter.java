package com.example.keepthem.frontend.activity_contacts;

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
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;

public class ContactAdapter extends ListAdapter<ContactListItem, ContactAdapter.ContactViewHolder> {

    private static final DiffUtil.ItemCallback<ContactListItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull ContactListItem oldItem, @NonNull ContactListItem newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull ContactListItem oldItem, @NonNull ContactListItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    public ContactAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.contact_item, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTextView;
        private final View statusAccentView;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.contact_name);
            statusAccentView = itemView.findViewById(R.id.contact_status_accent);
        }

        public void bind(ContactListItem contact) {
            nameTextView.setText(contact.getName());
            int colorRes = ConnectionStatusColorHelper.of(contact.getStatus());
            statusAccentView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), colorRes));
        }
    }
}