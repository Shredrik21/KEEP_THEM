package com.example.keepthem.frontend.activity_contacts;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.contact_detail.DetailIcons;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.frontend.helpers.StatusCopy;
import com.example.keepthem.frontend.helpers.StatusRingView;

/**
 * Contact rows of the list and of "Сегодня". The status shows as the ring colour and the line of
 * {@link StatusCopy}; the channel button opens the chat, the check logs a talk and warms the ring
 * up (it is off when a talk is already logged today).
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

    /** Tap on a row, its channel button or its check. */
    public interface OnContactAction {
        void onAction(ContactListItem contact);
    }

    private final OnContactAction onOpen;
    private final OnContactAction onTalked;
    private final OnContactAction onChannel;

    public ContactAdapter(
            OnContactAction onOpen, OnContactAction onTalked, OnContactAction onChannel) {
        super(DIFF_CALLBACK);
        this.onOpen = onOpen;
        this.onTalked = onTalked;
        this.onChannel = onChannel;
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
        holder.channelButton.setOnClickListener(v -> onChannel.onAction(item));
        holder.talkedButton.setOnClickListener(
                v -> {
                    v.setEnabled(false);
                    holder.avatarView.warmUp();
                    onTalked.onAction(item);
                });
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        private static final float DISABLED_ALPHA = 0.35f;

        private final StatusRingView avatarView;
        private final TextView nameTextView;
        private final TextView lineTextView;
        final ImageButton channelButton;
        final View talkedButton;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarView = itemView.findViewById(R.id.contact_avatar);
            nameTextView = itemView.findViewById(R.id.contact_name);
            lineTextView = itemView.findViewById(R.id.contact_status_text);
            channelButton = itemView.findViewById(R.id.contact_channel_button);
            talkedButton = itemView.findViewById(R.id.contact_talked_button);
        }

        void bind(ContactListItem contact) {
            Context context = itemView.getContext();
            avatarView.setName(contact.getName());
            avatarView.setSilence(contact.getStatus(), contact.getSilence());
            avatarView.setContentDescription(
                    context.getString(
                            R.string.contact_ring_description,
                            contact.getName(),
                            RuPlurals.format(context, R.array.days_count, contact.getDaysSince())));
            nameTextView.setText(contact.getName());
            String channelLabel =
                    contact.getLastChannel() == null
                            ? null
                            : context.getString(
                                    ContactDetailFragment.channelLabel(contact.getLastChannel()));
            lineTextView.setText(
                    StatusCopy.rowLine(
                            context,
                            contact.getStatus(),
                            contact.getDaysLeft(),
                            contact.getDaysSince(),
                            verbChannel(contact),
                            channelLabel));
            lineTextView.setTextColor(StatusCopy.lineColor(context, contact.getStatus()));
            bindChannel(context, contact.getQuickChannel());
            boolean done = contact.isTalkedToday();
            talkedButton.setEnabled(!done);
            talkedButton.setAlpha(done ? DISABLED_ALPHA : 1f);
            talkedButton.setContentDescription(
                    context.getString(R.string.contact_mark_talked, contact.getName()));
        }

        /** Verb channel: the one used last, else the saved one the row button opens. */
        private static ChannelType verbChannel(ContactListItem contact) {
            if (contact.getLastChannel() != null) return contact.getLastChannel();
            ContactChannel quick = contact.getQuickChannel();
            return quick == null ? null : quick.getType();
        }

        private void bindChannel(Context context, ContactChannel channel) {
            if (channel == null) {
                channelButton.setVisibility(View.GONE);
                return;
            }
            channelButton.setVisibility(View.VISIBLE);
            channelButton.setImageResource(DetailIcons.of(channel.getType()));
            channelButton.setContentDescription(
                    context.getString(
                            R.string.contact_open_channel,
                            context.getString(
                                    ContactDetailFragment.channelLabel(channel.getType()))));
        }
    }
}
