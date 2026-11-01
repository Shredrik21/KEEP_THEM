package com.example.keepthem.frontend.activity_contacts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;

/** One section label of the contacts list; it disappears while its section is empty. */
class SectionHeaderAdapter extends RecyclerView.Adapter<SectionHeaderAdapter.Holder> {
    @StringRes private final int title;
    private boolean visible;
    private int count;
    @Nullable private Runnable onClick;

    SectionHeaderAdapter(@StringRes int title) {
        this.title = title;
    }

    /** Number shown in titles with %1$d, e.g. "Пора написать · 3". */
    void setCount(int count) {
        if (this.count == count) return;
        this.count = count;
        if (visible) notifyItemChanged(0);
    }

    /** A tap on the label, e.g. to fold the open section back to one row. */
    void setOnClick(@Nullable Runnable onClick) {
        this.onClick = onClick;
    }

    void setVisible(boolean visible) {
        if (this.visible == visible) return;
        this.visible = visible;
        if (visible) notifyItemInserted(0);
        else notifyItemRemoved(0);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view =
                LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.contacts_section_header, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ((TextView) holder.itemView)
                .setText(holder.itemView.getContext().getString(title, count));
        holder.itemView.setOnClickListener(onClick == null ? null : v -> onClick.run());
        holder.itemView.setClickable(onClick != null);
    }

    @Override
    public int getItemCount() {
        return visible ? 1 : 0;
    }

    static class Holder extends RecyclerView.ViewHolder {
        Holder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
