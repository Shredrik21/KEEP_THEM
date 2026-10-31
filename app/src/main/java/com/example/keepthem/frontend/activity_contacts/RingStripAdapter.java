package com.example.keepthem.frontend.activity_contacts;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.frontend.helpers.StatusRingView;

/**
 * Rings of the "Пора пообщаться" strip (spec motion-home-contacts, item 4): 68dp ring, name and "N
 * дней" in the person's status colour, most urgent first. A tap opens the contact card.
 */
class RingStripAdapter extends ListAdapter<ContactListItem, RingStripAdapter.Holder> {
    private final ContactRowAdapter.OnRowAction onOpen;

    RingStripAdapter(ContactRowAdapter.OnRowAction onOpen) {
        super(ContactRowAdapter.DIFF);
        this.onOpen = onOpen;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view =
                LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.contacts_strip_item, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ContactListItem item = getItem(position);
        holder.bind(item);
        holder.itemView.setOnClickListener(v -> onOpen.onAction(item));
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final StatusRingView ring;
        private final TextView name;
        private final TextView days;

        Holder(@NonNull View itemView) {
            super(itemView);
            ring = itemView.findViewById(R.id.strip_ring);
            name = itemView.findViewById(R.id.strip_name);
            days = itemView.findViewById(R.id.strip_days);
        }

        void bind(ContactListItem contact) {
            Context context = itemView.getContext();
            ring.setInitial(contact.getName());
            ring.setStatus(contact.getStatus(), contact.getDaysSince(), contact.getThresholdDays());
            name.setText(contact.getName());
            days.setText(RuPlurals.format(context, R.array.days_count, contact.getDaysSince()));
            days.setTextColor(
                    ContextCompat.getColor(
                            context, ConnectionStatusColorHelper.textOf(contact.getStatus())));
            itemView.setContentDescription(ring.getContentDescription());
        }
    }
}
