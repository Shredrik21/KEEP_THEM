package com.example.keepthem.frontend.activity_contacts;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;

import java.util.List;

/**
 * The "Пора пообщаться" section of Contacts as one item of the list: a horizontal strip of rings
 * ({@link RingStripAdapter}); gone while nobody is open. The strip keeps a horizontal drag to
 * itself while it can still scroll that way, so the pager pages only from its ends.
 */
class StripSectionAdapter extends RecyclerView.Adapter<StripSectionAdapter.Holder> {
    private final RingStripAdapter rings;
    private boolean visible;

    StripSectionAdapter(ContactRowAdapter.OnRowAction onOpen) {
        rings = new RingStripAdapter(onOpen);
    }

    void submitList(List<ContactListItem> open) {
        rings.submitList(open);
        boolean show = !open.isEmpty();
        if (show == visible) return;
        visible = show;
        if (show) notifyItemInserted(0);
        else notifyItemRemoved(0);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerView strip =
                (RecyclerView)
                        LayoutInflater.from(parent.getContext())
                                .inflate(R.layout.contacts_strip, parent, false);
        strip.setLayoutManager(
                new LinearLayoutManager(parent.getContext(), RecyclerView.HORIZONTAL, false));
        strip.setAdapter(rings);
        strip.addOnItemTouchListener(new KeepHorizontalDrag(strip));
        return new Holder(strip);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {}

    @Override
    public int getItemCount() {
        return visible ? 1 : 0;
    }

    static class Holder extends RecyclerView.ViewHolder {
        Holder(@NonNull View itemView) {
            super(itemView);
        }
    }

    /** Claims the touch on down; gives it back on a vertical drag or past the strip's ends. */
    private static final class KeepHorizontalDrag extends RecyclerView.SimpleOnItemTouchListener {
        private final RecyclerView strip;
        private final int touchSlop;
        private float downX;
        private float downY;

        KeepHorizontalDrag(RecyclerView strip) {
            this.strip = strip;
            touchSlop = ViewConfiguration.get(strip.getContext()).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX();
                    downY = e.getY();
                    claim(true);
                    break;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getX() - downX;
                    float dy = e.getY() - downY;
                    if (Math.abs(dx) < touchSlop && Math.abs(dy) < touchSlop) break;
                    boolean horizontal = Math.abs(dx) > Math.abs(dy);
                    // dx > 0 drags the content right, i.e. scrolls back towards the start.
                    claim(horizontal && strip.canScrollHorizontally(dx > 0 ? -1 : 1));
                    break;
                default:
                    break;
            }
            return false;
        }

        private void claim(boolean claim) {
            if (strip.getParent() != null) {
                strip.getParent().requestDisallowInterceptTouchEvent(claim);
            }
        }
    }
}
