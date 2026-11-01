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
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.contact_detail.Rhythm;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.ContactTexts;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.example.keepthem.frontend.helpers.HoldTalkLayout;
import com.example.keepthem.frontend.helpers.ReminderPick;

/**
 * Rows of the W contacts page (spec, screen 3). The status is only colour: ring, card glow and, on
 * closed rings, the date of the last talk. Open rings (CHILLY, COLD) say how long it has been and
 * carry the "we talked" check; closed rings (HOT, WARM) show the rhythm, never a future date.
 */
class ContactRowAdapter extends ListAdapter<ContactListItem, ContactRowAdapter.Holder> {

    static final DiffUtil.ItemCallback<ContactListItem> DIFF =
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

    /** Ring closing time of StatusRingView; the talk is logged after it, so the row moves last. */
    private static final long CLOSE_MS = StatusRingView.CLOSE_MS;

    /** Corners of the row card (GlowCardDrawable). */
    private static final float CARD_RADIUS_DP = 18f;

    interface OnRowAction {
        void onAction(ContactListItem contact);
    }

    private final OnRowAction onOpen;
    private final OnRowAction onTalked;
    private ReminderPick.Marks marks = ReminderPick.Marks.NONE;

    ContactRowAdapter(OnRowAction onOpen, OnRowAction onTalked) {
        super(DIFF);
        this.onOpen = onOpen;
        this.onTalked = onTalked;
    }

    /** Bell marks: a note reminder due today or overdue (ReminderPick). */
    void setReminders(ReminderPick.Marks marks) {
        this.marks = marks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view =
                LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.contacts_row, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ContactListItem item = getItem(position);
        holder.bind(item);
        holder.ring.setReminderMark(marks.isDue(item.getId()));
        holder.card.setOnClickListener(v -> onOpen.onAction(item));
        // The check and a held finger (spec motion-home-contacts, hold to talk) are one action.
        Runnable talk =
                () -> {
                    if (holder.talking) return;
                    holder.talking = true;
                    holder.check.setEnabled(false);
                    holder.ring.animateClose();
                    holder.itemView.postDelayed(() -> onTalked.onAction(item), CLOSE_MS);
                };
        holder.check.setOnClickListener(v -> talk.run());
        holder.hold.setListener(talk::run);
    }

    static class Holder extends RecyclerView.ViewHolder {
        final HoldTalkLayout hold;
        final View glow;
        final View card;
        final StatusRingView ring;
        final View check;
        private boolean talking;
        private final TextView name;
        private final TextView caption;
        private final TextView when;
        private ConnectionStatus paintedStatus;

        Holder(@NonNull View itemView) {
            super(itemView);
            hold = (HoldTalkLayout) itemView;
            glow = itemView.findViewById(R.id.row_glow);
            card = itemView.findViewById(R.id.row_card);
            // The hold fills the card itself, not its halo room.
            hold.setFillTarget(card, CARD_RADIUS_DP);
            ring = itemView.findViewById(R.id.row_ring);
            name = itemView.findViewById(R.id.row_name);
            caption = itemView.findViewById(R.id.row_caption);
            when = itemView.findViewById(R.id.row_when);
            check = itemView.findViewById(R.id.row_check);
        }

        void bind(ContactListItem contact) {
            Context context = itemView.getContext();
            talking = false;
            paintCard(context, contact.getStatus());
            ring.setInitial(contact.getName());
            ring.setStatus(contact.getStatus(), contact.getDaysSince(), contact.getThresholdDays());
            name.setText(contact.getName());
            boolean open = contact.isWaiting();
            caption.setText(open ? openCaption(context, contact) : closedCaption(context, contact));
            check.setVisibility(open ? View.VISIBLE : View.GONE);
            check.setEnabled(open);
            check.setContentDescription(
                    context.getString(R.string.contact_mark_talked, contact.getName()));
            when.setVisibility(open ? View.GONE : View.VISIBLE);
            if (!open) {
                when.setText(ContactTexts.daysAgo(context, contact.getDaysSince()));
                when.setTextColor(
                        ContextCompat.getColor(
                                context, ConnectionStatusColorHelper.textOf(contact.getStatus())));
            }
        }

        /** The card is rebuilt only when the status changes; rows of one status share halos. */
        private void paintCard(Context context, ConnectionStatus status) {
            if (status == paintedStatus) return;
            paintedStatus = status;
            glow.setBackground(
                    new GlowCardDrawable(
                            context, status, glow.getPaddingStart(), glow.getPaddingTop()));
        }

        /** "Давно не общались · 20 дней" (COLD) or "Общались 13 дней назад" (CHILLY). */
        private static String openCaption(Context context, ContactListItem contact) {
            int forms =
                    contact.getStatus() == ConnectionStatus.COLD
                            ? R.array.w_open_long
                            : R.array.w_open_ago;
            return RuPlurals.format(context, forms, contact.getDaysSince());
        }

        private static String closedCaption(Context context, ContactListItem contact) {
            return Rhythm.text(context, contact.getThresholdDays());
        }
    }
}
