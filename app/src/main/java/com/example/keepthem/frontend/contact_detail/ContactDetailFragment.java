package com.example.keepthem.frontend.contact_detail;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.usecase.contact.UpdateContactUseCase;
import com.example.keepthem.usecase.interaction.LogInteractionUseCase;
import com.example.keepthem.usecase.note.SaveNoteUseCase;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;

/**
 * Contact screen (nav_graph destination {@code contactDetail}, argument {@link #ARG_CONTACT_ID}).
 */
public class ContactDetailFragment extends Fragment {

    public static final String ARG_CONTACT_ID = "contactId";
    private static final long NO_DATE = -1L;
    private static final String STATE_PENDING_CHANNEL = "pendingChannel";
    private static final int REMINDER_HOUR = 10;

    private AppContainer container;
    private UUID contactId;
    private Contact contact;
    private Note editedNote;
    /** Channel opened from this screen; asked about when the user comes back. */
    private ChannelType pendingChannel;

    public ContactDetailFragment() {
        super(R.layout.fragment_contact_detail);
    }

    public static Bundle args(UUID contactId) {
        Bundle bundle = new Bundle();
        bundle.putString(ARG_CONTACT_ID, contactId.toString());
        return bundle;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString(STATE_PENDING_CHANNEL);
            if (saved != null) pendingChannel = ChannelType.valueOf(saved);
        }
        container = AppContainer.from(requireContext());
        contactId = UUID.fromString(requireArguments().getString(ARG_CONTACT_ID));
        ContactDetailViewModel viewModel =
                new ViewModelProvider(this, container.contactDetailViewModelFactory(contactId))
                        .get(ContactDetailViewModel.class);

        viewModel
                .getHeader()
                .observe(getViewLifecycleOwner(), header -> renderHeader(view, header));
        viewModel
                .getChannels()
                .observe(getViewLifecycleOwner(), list -> renderChannels(view, list));
        viewModel.getNotes().observe(getViewLifecycleOwner(), list -> renderNotes(view, list));
        viewModel.getHistory().observe(getViewLifecycleOwner(), list -> renderHistory(view, list));

        view.findViewById(R.id.detail_log_button).setOnClickListener(v -> logInteraction(view));
        view.findViewById(R.id.detail_note_save_button).setOnClickListener(v -> saveNote(view, NO_DATE));
        view.findViewById(R.id.detail_note_remind_button).setOnClickListener(v -> pickReminder(view));
        view.findViewById(R.id.detail_save_button).setOnClickListener(v -> saveContact(view));
        view.findViewById(R.id.detail_delete_button).setOnClickListener(v -> confirmDelete());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingChannel != null) outState.putString(STATE_PENDING_CHANNEL, pendingChannel.name());
    }

    private void renderHeader(View view, ContactDetailViewModel.Header header) {
        if (header == null) return;
        boolean first = contact == null;
        contact = header.contact;
        ((TextView) view.findViewById(R.id.detail_name)).setText(contact.getName());
        ((TextView) view.findViewById(R.id.detail_status))
                .setText(
                        getString(
                                R.string.detail_status_format,
                                getString(statusLabel(header.status)),
                                header.daysLeft));
        view.findViewById(R.id.detail_status_accent)
                .setBackgroundColor(
                        ContextCompat.getColor(
                                requireContext(), ConnectionStatusColorHelper.of(header.status)));
        if (first) {
            ((EditText) view.findViewById(R.id.detail_name_field)).setText(contact.getName());
            ((EditText) view.findViewById(R.id.detail_threshold_field))
                    .setText(String.valueOf(contact.getThresholdDays()));
        }
    }

    private void renderChannels(View view, List<ContactChannel> channels) {
        LinearLayout list = view.findViewById(R.id.detail_channels_list);
        list.removeAllViews();
        if (channels == null || channels.isEmpty()) {
            list.addView(row(getString(R.string.detail_no_channels)));
            return;
        }
        for (ContactChannel channel : channels) {
            TextView row = row(getString(channelLabel(channel.getType())) + ": " + channel.getHandle());
            row.setOnClickListener(v -> openChannel(channel));
            list.addView(row);
        }
    }

    private void renderNotes(View view, List<Note> notes) {
        LinearLayout list = view.findViewById(R.id.detail_notes_list);
        list.removeAllViews();
        if (notes == null || notes.isEmpty()) {
            list.addView(row(getString(R.string.there_is_no_notes_yet_message)));
            return;
        }
        for (Note note : notes) {
            String reminder = note.getNotificationDate() > 0
                    ? " ⏰ " + DateFormat.format("dd.MM HH:mm", note.getNotificationDate()) : "";
            TextView row = row("• " + note.getTitle() + reminder);
            row.setOnClickListener(v -> startEditing(view, note));
            row.setOnLongClickListener(
                    v -> {
                        deleteNote(note);
                        return true;
                    });
            list.addView(row);
        }
    }

    private void renderHistory(View view, List<Interaction> history) {
        LinearLayout list = view.findViewById(R.id.detail_history_list);
        list.removeAllViews();
        if (history == null || history.isEmpty()) {
            list.addView(row(getString(R.string.detail_no_history)));
            return;
        }
        for (Interaction interaction : history) {
            StringBuilder text =
                    new StringBuilder(
                            DateFormat.format("dd.MM.yyyy HH:mm", interaction.getTimestamp()));
            if (interaction.getChannel() != null) {
                text.append(" · ").append(getString(channelLabel(interaction.getChannel())));
            }
            if (interaction.getComment() != null)
                text.append(" · ").append(interaction.getComment());
            list.addView(row(text.toString()));
        }
    }

    private void logInteraction(View view) {
        EditText comment = view.findViewById(R.id.detail_comment_field);
        container
                .logInteractionUseCase()
                .execute(
                        contactId,
                        null,
                        comment.getText().toString(),
                        new LogInteractionUseCase.Listener() {
                            @Override
                            public void onLogged() {
                                if (!isAdded()) return;
                                comment.setText("");
                                toast(getString(R.string.detail_logged_message));
                            }

                            @Override
                            public void onFailed(String error) {
                                toast(error);
                            }
                        });
    }

    /** Phase 7: opens the channel app; on return asks whether the talk happened. */
    private void openChannel(ContactChannel channel) {
        if (channel.getType() == ChannelType.MEET) {
            askDidTalk(channel.getType());
            return;
        }
        if (ChannelLauncher.open(requireContext(), channel)) {
            pendingChannel = channel.getType();
        } else {
            toast(getString(R.string.channel_open_failed));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (pendingChannel == null) return;
        ChannelType channel = pendingChannel;
        pendingChannel = null;
        askDidTalk(channel);
    }

    private void askDidTalk(ChannelType channel) {
        new AlertDialog.Builder(requireContext())
                .setMessage(getString(R.string.channel_did_talk, getString(channelLabel(channel))))
                .setNegativeButton(R.string.channel_did_talk_no, null)
                .setPositiveButton(R.string.channel_did_talk_yes, (dialog, which) -> logWith(channel))
                .show();
    }

    private void logWith(ChannelType channel) {
        container.logInteractionUseCase().execute(contactId, channel, null,
                new LogInteractionUseCase.Listener() {
                    @Override
                    public void onLogged() {
                        toast(getString(R.string.detail_logged_message));
                    }

                    @Override
                    public void onFailed(String error) {
                        toast(error);
                    }
                });
    }

    private void startEditing(View view, Note note) {
        editedNote = note;
        ((EditText) view.findViewById(R.id.detail_note_field)).setText(note.getTitle());
    }

    /** Date picker; the reminder fires at {@link #REMINDER_HOUR}:00 of the chosen day. */
    private void pickReminder(View view) {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            Calendar at = Calendar.getInstance();
            at.set(year, month, day, REMINDER_HOUR, 0, 0);
            at.set(Calendar.MILLISECOND, 0);
            saveNote(view, at.getTimeInMillis());
            toast(getString(R.string.detail_note_reminder_set, DateFormat.format("dd.MM.yyyy HH:mm", at)));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void saveNote(View view, long reminderAt) {
        EditText field = view.findViewById(R.id.detail_note_field);
        SaveNoteUseCase.Listener listener =
                new SaveNoteUseCase.Listener() {
                    @Override
                    public void onSaved() {
                        if (!isAdded()) return;
                        field.setText("");
                        editedNote = null;
                    }

                    @Override
                    public void onFailed(String error) {
                        toast(error);
                    }
                };
        String title = field.getText().toString();
        if (editedNote != null) {
            long date = reminderAt == NO_DATE ? editedNote.getNotificationDate() : reminderAt;
            container
                    .saveNoteUseCase()
                    .edit(editedNote, title, date, listener);
        } else {
            long date = reminderAt == NO_DATE ? SaveNoteUseCase.NO_REMINDER : reminderAt;
            container
                    .saveNoteUseCase()
                    .create(contactId, title, date, listener);
        }
    }

    private void deleteNote(Note note) {
        container
                .saveNoteUseCase()
                .delete(
                        note.getId(),
                        new SaveNoteUseCase.Listener() {
                            @Override
                            public void onSaved() {
                                toast(getString(R.string.detail_note_deleted_message));
                            }

                            @Override
                            public void onFailed(String error) {
                                toast(error);
                            }
                        });
    }

    private void saveContact(View view) {
        if (contact == null) return;
        String name =
                ((EditText) view.findViewById(R.id.detail_name_field)).getText().toString().trim();
        String days =
                ((EditText) view.findViewById(R.id.detail_threshold_field))
                        .getText()
                        .toString()
                        .trim();
        container
                .updateContactUseCase()
                .update(
                        contact,
                        name,
                        days,
                        new UpdateContactUseCase.Listener() {
                            @Override
                            public void onDone() {
                                toast(getString(R.string.detail_saved_message));
                            }

                            @Override
                            public void onFailed(String error) {
                                toast(error);
                            }
                        });
    }

    private void confirmDelete() {
        if (contact == null) return;
        new AlertDialog.Builder(requireContext())
                .setMessage(getString(R.string.detail_delete_confirm, contact.getName()))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(
                        R.string.detail_delete_button, (dialog, which) -> deleteContact())
                .show();
    }

    private void deleteContact() {
        container
                .updateContactUseCase()
                .delete(
                        contact,
                        new UpdateContactUseCase.Listener() {
                            @Override
                            public void onDone() {
                                if (!isAdded()) return;
                                toast(getString(R.string.detail_deleted_message));
                                NavHostFragment.findNavController(ContactDetailFragment.this)
                                        .popBackStack();
                            }

                            @Override
                            public void onFailed(String error) {
                                toast(error);
                            }
                        });
    }

    private TextView row(String text) {
        TextView row = new TextView(requireContext(), null, 0, R.style.DetailRow);
        row.setText(text);
        return row;
    }

    private void toast(String text) {
        if (isAdded()) Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show();
    }

    static int statusLabel(ConnectionStatus status) {
        switch (status) {
            case HOT:
                return R.string.status_hot;
            case WARM:
                return R.string.status_warm;
            case CHILLY:
                return R.string.status_chilly;
            default:
                return R.string.status_cold;
        }
    }

    public static int channelLabel(ChannelType type) {
        switch (type) {
            case CALL:
                return R.string.channel_call;
            case TELEGRAM:
                return R.string.channel_telegram;
            case VK:
                return R.string.channel_vk;
            default:
                return R.string.channel_meet;
        }
    }
}
