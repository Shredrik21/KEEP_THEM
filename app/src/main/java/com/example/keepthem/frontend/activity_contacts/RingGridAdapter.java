package com.example.keepthem.frontend.activity_contacts;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.HoldTalkLayout;
import com.example.keepthem.frontend.helpers.ReminderPick;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.frontend.helpers.StatusRingView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The "Пора пообщаться" section of Contacts as a grid of rings, four a row (spec
 * motion-home-contacts, item 4, the developer 2026-10-31: no horizontal scroll, so a horizontal
 * swipe always pages). Most urgent first; one row (developer 2026-11-01): with more than {@link #MAX_CELLS} people the first three
 * show and the fourth cell is "ещё N"; it opens the whole section, closed again by its last cell
 * "Свернуть" or a tap on the section label. A tap on a ring
 * opens the person, a held finger closes the ring and marks the talk.
 */
class RingGridAdapter extends ListAdapter<RingGridAdapter.Cell, RecyclerView.ViewHolder> {
    static final int COLUMNS = 4;
    static final int MAX_CELLS = 4;

    /** {@link Cell#more()} of the last cell of an opened section: "Свернуть". */
    static final int COLLAPSE = -1;

    private static final int TYPE_RING = 0;
    private static final int TYPE_MORE = 1;

    /** A person; with {@code person} null, "ещё N" ({@code more} = N) or "Свернуть" ({@link #COLLAPSE}). */
    record Cell(@Nullable ContactListItem person, int more) {}

    private static final DiffUtil.ItemCallback<Cell> DIFF =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull Cell oldCell, @NonNull Cell newCell) {
                    if (oldCell.person() == null || newCell.person() == null) {
                        return oldCell.person() == newCell.person();
                    }
                    return oldCell.person().getId().equals(newCell.person().getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Cell oldCell, @NonNull Cell newCell) {
                    return Objects.equals(oldCell, newCell);
                }
            };

    private final ContactRowAdapter.OnRowAction onOpen;
    private final ContactRowAdapter.OnRowAction onTalked;
    private List<ContactListItem> people = List.of();
    private boolean expanded;
    private ReminderPick.Marks marks = ReminderPick.Marks.NONE;

    RingGridAdapter(ContactRowAdapter.OnRowAction onOpen, ContactRowAdapter.OnRowAction onTalked) {
        super(DIFF);
        this.onOpen = onOpen;
        this.onTalked = onTalked;
    }

    void submitPeople(List<ContactListItem> open) {
        people = List.copyOf(open);
        submitList(cells(people, expanded));
    }

    /** One row: up to four people, or three and "ещё N"; opened: everyone and "Свернуть". */
    static List<Cell> cells(List<ContactListItem> people, boolean expanded) {
        List<Cell> cells = new ArrayList<>();
        boolean folded = !expanded && people.size() > MAX_CELLS;
        int shown = folded ? MAX_CELLS - 1 : people.size();
        for (int i = 0; i < shown; i++) cells.add(new Cell(people.get(i), 0));
        if (folded) cells.add(new Cell(null, people.size() - shown));
        if (expanded && people.size() > MAX_CELLS) cells.add(new Cell(null, COLLAPSE));
        return cells;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).person() == null ? TYPE_MORE : TYPE_RING;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_MORE) {
            return new MoreHolder(inflater.inflate(R.layout.contacts_ring_more, parent, false));
        }
        return new RingHolder(inflater.inflate(R.layout.contacts_ring_cell, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Cell cell = getItem(position);
        if (holder instanceof MoreHolder) {
            ((MoreHolder) holder).bind(cell.more());
            ((MoreHolder) holder)
                    .cell
                    .setOnClickListener(v -> {
                        if (cell.more() == COLLAPSE) collapse();
                        else expand();
                    });
            return;
        }
        RingHolder ring = (RingHolder) holder;
        ContactListItem person = cell.person();
        ring.bind(person);
        ring.ring.setReminderMark(marks.isDue(person.getId()));
        ring.cell.setOnClickListener(v -> onOpen.onAction(person));
        ring.hold.setListener(
                () -> {
                    // The ring is closed already: only its bloom, then the talk is logged.
                    ring.ring.animateClose();
                    ring.itemView.postDelayed(
                            () -> onTalked.onAction(person), StatusRingView.CLOSE_MS);
                });
    }

    /** Bell marks: a note reminder due today or overdue (ReminderPick). */
    void setReminders(ReminderPick.Marks marks) {
        this.marks = marks;
        notifyDataSetChanged();
    }

    private void expand() {
        expanded = true;
        submitList(cells(people, true));
    }

    /** Back to one row; also a tap on the section label. False when it was not open. */
    boolean collapse() {
        if (!expanded) return false;
        expanded = false;
        submitList(cells(people, false));
        return true;
    }

    static class RingHolder extends RecyclerView.ViewHolder {
        final HoldTalkLayout hold;
        final View cell;
        final StatusRingView ring;
        private final TextView name;
        private final TextView days;

        RingHolder(@NonNull View itemView) {
            super(itemView);
            hold = (HoldTalkLayout) itemView;
            cell = itemView.findViewById(R.id.ring_cell);
            ring = itemView.findViewById(R.id.ring_cell_ring);
            name = itemView.findViewById(R.id.ring_cell_name);
            days = itemView.findViewById(R.id.ring_cell_days);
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
            cell.setContentDescription(ring.getContentDescription());
        }
    }

    static class MoreHolder extends RecyclerView.ViewHolder {
        final View cell;
        private final TextView count;
        private final TextView caption;

        MoreHolder(@NonNull View itemView) {
            super(itemView);
            cell = itemView.findViewById(R.id.ring_more);
            count = itemView.findViewById(R.id.ring_more_count);
            caption = itemView.findViewById(R.id.ring_more_caption);
        }

        void bind(int more) {
            Context context = itemView.getContext();
            if (more == COLLAPSE) {
                count.setText(R.string.w_contacts_collapse_arrow);
                caption.setText(R.string.w_contacts_collapse);
                cell.setContentDescription(context.getString(R.string.w_contacts_collapse));
                return;
            }
            count.setText("+" + more);
            caption.setText(R.string.w_contacts_more);
            cell.setContentDescription(
                    context.getString(R.string.w_contacts_more_description, more));
        }
    }
}
