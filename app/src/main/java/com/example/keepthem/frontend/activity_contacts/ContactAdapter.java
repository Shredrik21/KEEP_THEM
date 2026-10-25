package com.example.keepthem.frontend.activity_contacts;

import android.content.Context;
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
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.ContactTexts;
import com.example.keepthem.frontend.helpers.StatusRingView;

/**
 * Rows of one section of the contacts list (design canvas, Row). The status shows only as the ring
 * colour and the hint: waiting contacts get "позвони" / "напиши" by their last channel, warm ones
 * "через N дн", hot ones nothing.
 */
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

    /** Tap on a row or on its check button. */
    public interface OnContactAction {
        void onAction(ContactListItem contact);
    }

    private final OnContactAction onOpen;
    private final OnContactAction onTalked;

    public ContactAdapter(OnContactAction onOpen, OnContactAction onTalked) {
        super(DIFF_CALLBACK);
        this.onOpen = onOpen;
        this.onTalked = onTalked;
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
        holder.itemView.setOnClickListener(v -> onOpen.onAction(item));
        holder.talkedButton.setOnClickListener(v -> onTalked.onAction(item));
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private static final float DISABLED_ALPHA = 0.35f;
        private final StatusRingView avatarView;
        private final TextView nameTextView;
        private final TextView subTextView;
        private final TextView hintTextView;
        final View talkedButton;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarView = itemView.findViewById(R.id.contact_avatar);
            nameTextView = itemView.findViewById(R.id.contact_name);
            subTextView = itemView.findViewById(R.id.contact_status_text);
            hintTextView = itemView.findViewById(R.id.contact_hint);
            talkedButton = itemView.findViewById(R.id.contact_talked_button);
        }

        void bind(ContactListItem contact) {
            Context context = itemView.getContext();
            avatarView.setName(contact.getName());
            avatarView.setStatus(
                    contact.getStatus(), contact.getDaysLeft(), contact.getThresholdDays());
            nameTextView.setText(contact.getName());
            subTextView.setText(subtitle(context, contact));
            bindHint(context, contact);
            talkedButton.setContentDescription(
                    context.getString(R.string.contact_mark_talked, contact.getName()));
            talkedButton.setEnabled(!contact.isTalkedToday());
            talkedButton.setAlpha(contact.isTalkedToday() ? DISABLED_ALPHA : 1f);
        }

        private static String subtitle(Context context, ContactListItem contact) {
            String when = ContactTexts.daysAgo(context, contact.getDaysSince());
            if (contact.getLastChannel() == null) return when;
            String channel =
                    context.getString(ContactDetailFragment.channelLabel(contact.getLastChannel()));
            return context.getString(R.string.contact_sub_with_channel, channel, when);
        }

        private void bindHint(Context context, ContactListItem contact) {
            switch (contact.getStatus()) {
                case CHILLY:
                case COLD:
                    hintTextView.setText(ContactTexts.actionHint(contact.getLastChannel()));
                    hintTextView.setTextColor(ContactTexts.textColor(context, contact.getStatus()));
                    hintTextView.setVisibility(View.VISIBLE);
                    break;
                case WARM:
                    hintTextView.setText(
                            context.getString(
                                    R.string.contact_in_days, (int) contact.getDaysLeft()));
                    hintTextView.setTextColor(
                            ContextCompat.getColor(context, R.color.secondary_text));
                    hintTextView.setVisibility(View.VISIBLE);
                    break;
                default:
                    hintTextView.setVisibility(View.GONE);
            }
        }
    }
}
