package com.example.keepthem.frontend.activity_add_contact;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.usecase.contact.CreateContactUseCase;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class AddContactFragment extends Fragment implements CreateContactUseCase.Listener {

    private static final String STATE_HANDLES = "handles";
    private static final String STATE_NOTES = "notes";

    private EditText nameTextFieldInput;
    private EditText thresholdDaysTextFieldInput;
    private TextView channelsSummary;
    private TextView notesSummary;
    private final Map<ChannelType, String> handles = new EnumMap<>(ChannelType.class);
    private final ArrayList<String> noteTitles = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contact, container, false);

        nameTextFieldInput = view.findViewById(R.id.contact_name_text_field);
        thresholdDaysTextFieldInput = view.findViewById(R.id.threshold_days_text_field);
        channelsSummary = view.findViewById(R.id.connect_with_text_view);
        notesSummary = view.findViewById(R.id.empty_notes_text_view);
        restore(savedInstanceState);
        if (savedInstanceState == null) {
            thresholdDaysTextFieldInput.setText(
                    String.valueOf(AppSettings.of(requireContext()).getDefaultThresholdDays()));
        }

        view.findViewById(R.id.add_contact_accept_button).setOnClickListener(v -> {
            String name = nameTextFieldInput.getText().toString().trim();
            String days = thresholdDaysTextFieldInput.getText().toString().trim();
            AppContainer.from(requireContext()).createContactUseCase()
                    .execute(name, days, new EnumMap<>(handles), List.copyOf(noteTitles), this);
        });
        view.findViewById(R.id.connect_with_calls_button).setOnClickListener(v -> askHandle(ChannelType.CALL));
        view.findViewById(R.id.connect_with_telegram_button).setOnClickListener(v -> askHandle(ChannelType.TELEGRAM));
        view.findViewById(R.id.connect_with_vk_button).setOnClickListener(v -> askHandle(ChannelType.VK));
        view.findViewById(R.id.add_note_button).setOnClickListener(v -> askNote());
        view.findViewById(R.id.add_contact_return_button).setOnClickListener(v -> closeFragment());
        renderSummaries();
        return view;
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        ArrayList<String> flat = new ArrayList<>();
        for (Map.Entry<ChannelType, String> entry : handles.entrySet()) {
            flat.add(entry.getKey().name());
            flat.add(entry.getValue());
        }
        outState.putStringArrayList(STATE_HANDLES, flat);
        outState.putStringArrayList(STATE_NOTES, noteTitles);
    }

    @Override
    public void onCreated() {
        if(!isAdded()) return;
        Toast.makeText(requireContext(), R.string.contact_created_message, Toast.LENGTH_SHORT).show();
        closeFragment();

    }

    @Override
    public void onFailed(String error) {
        if(!isAdded()) return;
        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
     }

    private void restore(Bundle state) {
        if (state == null) return;
        ArrayList<String> flat = state.getStringArrayList(STATE_HANDLES);
        if (flat != null) {
            for (int i = 0; i + 1 < flat.size(); i += 2) {
                handles.put(ChannelType.valueOf(flat.get(i)), flat.get(i + 1));
            }
        }
        ArrayList<String> notes = state.getStringArrayList(STATE_NOTES);
        if (notes != null) noteTitles.addAll(notes);
    }

    private void askHandle(ChannelType type) {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.add_contact_channel_hint);
        input.setInputType(type == ChannelType.CALL ? InputType.TYPE_CLASS_PHONE : InputType.TYPE_CLASS_TEXT);
        String current = handles.get(type);
        if (current != null) input.setText(current);
        new AlertDialog.Builder(requireContext())
                .setTitle(ContactDetailFragment.channelLabel(type))
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String handle = input.getText().toString().trim();
                    if (handle.isEmpty()) handles.remove(type);
                    else handles.put(type, handle);
                    renderSummaries();
                })
                .show();
    }

    private void askNote() {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.add_contact_note_hint);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.notes_title)
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String title = input.getText().toString().trim();
                    if (!title.isEmpty()) noteTitles.add(title);
                    renderSummaries();
                })
                .show();
    }

    private void renderSummaries() {
        if (handles.isEmpty()) {
            channelsSummary.setVisibility(View.GONE);
        } else {
            List<String> parts = new ArrayList<>();
            for (Map.Entry<ChannelType, String> entry : handles.entrySet()) {
                parts.add(getString(ContactDetailFragment.channelLabel(entry.getKey())) + " " + entry.getValue());
            }
            channelsSummary.setText(getString(R.string.add_contact_channels_format, String.join(", ", parts)));
            channelsSummary.setVisibility(View.VISIBLE);
        }
        if (noteTitles.isEmpty()) {
            notesSummary.setText(R.string.there_is_no_notes_yet_message);
        } else {
            notesSummary.setText("• " + String.join("\n• ", noteTitles));
        }
    }

    private void closeFragment() {
        NavHostFragment.findNavController(this).popBackStack();
    }
}
