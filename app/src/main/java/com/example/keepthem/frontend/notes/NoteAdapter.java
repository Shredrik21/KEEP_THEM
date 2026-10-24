package com.example.keepthem.frontend.notes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.note.domain.Note;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> noteList;
    private OnNoteClickListener onNoteClickListener;

    public interface OnNoteClickListener {
        void onNoteClick(Note note);

        void onAddNoteClick();
    }

    public void setOnNoteClickListener(OnNoteClickListener listener) {
        this.onNoteClickListener = listener;
    }

    public void setActionListener(OnNoteClickListener listener) {
        this.onNoteClickListener = listener;
    }

    public void setNoteList(List<Note> notes) {
        this.noteList = notes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view =
                LayoutInflater.from(parent.getContext()).inflate(R.layout.note_item, parent, false);
        return new NoteViewHolder(view, onNoteClickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        if (noteList != null && position < noteList.size()) {
            Note note = noteList.get(position);
            holder.bind(note);
        }
    }

    @Override
    public int getItemCount() {
        return noteList != null ? noteList.size() : 0;
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        private TextView noteTitleTextView;
        private OnNoteClickListener listener;

        public NoteViewHolder(@NonNull View itemView, OnNoteClickListener listener) {
            super(itemView);
            this.listener = listener;
            noteTitleTextView = itemView.findViewById(R.id.note_title_text_view);
        }

        public void bind(Note note) {
            noteTitleTextView.setText(note.getTitle());
            itemView.setOnClickListener(
                    v -> {
                        if (listener != null) {
                            listener.onNoteClick(note);
                        }
                    });
        }
    }
}
