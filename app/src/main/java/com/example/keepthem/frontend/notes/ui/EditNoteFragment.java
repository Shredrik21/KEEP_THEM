package com.example.keepthem.frontend.notes.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.keepthem.R;
import com.example.keepthem.backend.models.Note;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.Calendar;

public class EditNoteFragment extends Fragment {

    private static final String ARG_NOTE_ID = "note_id";

    private ContactRepository contactRepository;
    private Spinner noteTypeSpinner;
    private TextView noteTitleInput;
    private TextView noteDescriptionInput;
    private Button notificationDateButton;
    private Button saveNoteButton;
    private Button deleteNoteButton;

    private long notificationDate = 0;
    private int noteId;
    private Note note;

    public EditNoteFragment() {
        // Required empty public constructor
    }

    public static EditNoteFragment newInstance(int noteId) {
        EditNoteFragment fragment = new EditNoteFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_NOTE_ID, noteId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_edit_note, container, false);

        contactRepository = new ContactRepository(getActivity());

        if (getArguments() != null) {
            noteId = getArguments().getInt(ARG_NOTE_ID);
            note = contactRepository.getNoteById(noteId);
        }

        initializeViews(view);
        setupDatePicker();
        setupSaveButton();
        setupDeleteButton();
        populateFields();

        return view;
    }

    private void initializeViews(View view) {
        noteTitleInput = view.findViewById(R.id.note_title_input);
        noteDescriptionInput = view.findViewById(R.id.note_description_input);
        noteTypeSpinner = view.findViewById(R.id.note_type_spinner);
        notificationDateButton = view.findViewById(R.id.notification_date_button);
        saveNoteButton = view.findViewById(R.id.save_note_button);
        deleteNoteButton = view.findViewById(R.id.delete_note_button);
    }

    private void populateFields() {
        if (note != null) {
            noteTitleInput.setText(note.getTitle());
            noteDescriptionInput.setText(note.getDescription());
            
            if (note.getNotificationDate() > 0) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(note.getNotificationDate());
                int day = calendar.get(Calendar.DAY_OF_MONTH);
                int month = calendar.get(Calendar.MONTH);
                int year = calendar.get(Calendar.YEAR);
                notificationDateButton.setText("Выбрано: " + day + "/" + (month + 1) + "/" + year);
                notificationDate = note.getNotificationDate();
            }
        }
    }

    private void setupDatePicker() {
        notificationDateButton.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    requireContext(),
                    (view, year1, month1, dayOfMonth) -> {
                        Calendar selectedDate = Calendar.getInstance();
                        selectedDate.set(year1, month1, dayOfMonth);
                        notificationDate = selectedDate.getTimeInMillis();
                        
                        notificationDateButton.setText("Выбрано: " + dayOfMonth + "/" + (month1 + 1) + "/" + year1);
                    },
                    year, month, day);

            datePickerDialog.show();
        });
    }

    private void setupSaveButton() {
        saveNoteButton.setOnClickListener(v -> {
            String title = noteTitleInput.getText().toString().trim();
            String description = noteDescriptionInput.getText().toString().trim();
            String type = noteTypeSpinner.getSelectedItem().toString();

            if (title.isEmpty()) {
                Toast.makeText(getActivity(), "Введите название заметки", Toast.LENGTH_SHORT).show();
                return;
            }

            if (note != null) {
                note.setTitle(title);
                note.setDescription(description);
                note.setType(type);
                note.setNotificationDate(notificationDate);
                contactRepository.updateNote(note);

                Toast.makeText(getActivity(), "Заметка обновлена", Toast.LENGTH_SHORT).show();
            }

            FragmentActivity activity = getActivity();
            if (activity != null) {
                activity.onBackPressed();
            }
        });
    }

    private void setupDeleteButton() {
        deleteNoteButton.setOnClickListener(v -> {
            if (note != null) {
                contactRepository.deleteNote(note);
                Toast.makeText(getActivity(), "Заметка удалена", Toast.LENGTH_SHORT).show();

                FragmentActivity activity = getActivity();
                if (activity != null) {
                    activity.onBackPressed();
                }
            }
        });
    }
}
