package com.example.keepthem.frontend.contact_detail;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.keepthem.R;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.frontend.helpers.ContactTexts;
import com.example.keepthem.frontend.helpers.StatusCopy;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.frontend.helpers.TalkLogger;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.usecase.contact.UpdateContactUseCase;
import com.example.keepthem.usecase.interaction.LogInteractionUseCase;
import com.example.keepthem.usecase.note.SaveNoteUseCase;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.EnumSet;
import java.util.Set;
import java.util.List;
import java.util.UUID;

/**
 * Contact screen (nav_graph destination {@code contactDetail}, argument {@link #ARG_CONTACT_ID}).
 */
public class ContactDetailFragment extends Fragment {

    public static final String ARG_CONTACT_ID = "contactId";
    private static final long NO_DATE = -1L;
    private static final String STATE_PENDING_CHANNEL = "pendingChannel";
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final int PILL_ALPHA = 0x1F;
    private static final int MENU_EDIT = 1;
    private static final int EMPTY_NOTES_SP = 16;
    private static final int MENU_DELETE = 2;


    private AppContainer container;
    private UUID contactId;
    private Contact contact;
    private Note editedNote;
    private List<ContactChannel> shownChannels = List.of();
    private List<Interaction> shownHistory = List.of();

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
        keepBelowSystemBars(view);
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
        view.findViewById(R.id.detail_note_save_button)
                .setOnClickListener(v -> saveNote(view, NO_DATE));
        view.findViewById(R.id.detail_note_remind_button)
                .setOnClickListener(v -> pickReminder(view));
        view.findViewById(R.id.detail_save_button).setOnClickListener(v -> saveContact(view));
        view.findViewById(R.id.detail_delete_button).setOnClickListener(v -> confirmDelete());
        view.findViewById(R.id.detail_back_button)
                .setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        view.findViewById(R.id.detail_edit_button)
                .setOnClickListener(v -> toggle(view.findViewById(R.id.detail_edit_section)));
        view.findViewById(R.id.detail_notes_add)
                .setOnClickListener(v -> toggle(view.findViewById(R.id.detail_note_input_row)));
    }

    /** Edge-to-edge: the screen starts below the status bar and ends above the navigation bar. */
    private static void keepBelowSystemBars(View root) {
        int top = root.getPaddingTop();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            v.getPaddingLeft(),
                            top + bars.top,
                            v.getPaddingRight(),
                            bottom + bars.bottom);
                    return insets;
                });
        ViewCompat.requestApplyInsets(root);
    }

    private static void toggle(View section) {
        section.setVisibility(section.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingChannel != null)
            outState.putString(STATE_PENDING_CHANNEL, pendingChannel.name());
    }

    private void renderHeader(View view, ContactDetailViewModel.Header header) {
        if (header == null) return;
        boolean first = contact == null;
        contact = header.contact;
        int threshold = contact.getThresholdDays();
        long now = System.currentTimeMillis();
        long daysSince = Math.max(0, (now - contact.getLastInteraction()) / DAY_MS);
        StatusRingView avatar = view.findViewById(R.id.detail_avatar);
        avatar.setSilence(
                header.status,
                threshold <= 0
                        ? 0d
                        : (now - contact.getLastInteraction()) / (double) (threshold * DAY_MS));
        avatar.setDays(
                daysSince,
                RuPlurals.word(requireContext(), R.array.days_word, daysSince),
                getString(R.string.detail_ring_description, contact.getName(), daysSince));
        ((TextView) view.findViewById(R.id.detail_name)).setText(contact.getName());
        renderMood(view.findViewById(R.id.detail_status), header.status);
        ((TextView) view.findViewById(R.id.detail_talked_ago))
                .setText(
                        getString(
                                R.string.detail_talked_ago,
                                ContactTexts.daysAgo(requireContext(), daysSince)));
        ((TextView) view.findViewById(R.id.detail_limit))
                .setText(RuPlurals.format(requireContext(), R.array.detail_limit, threshold));
        if (first) {
            ((EditText) view.findViewById(R.id.detail_name_field)).setText(contact.getName());
            ((EditText) view.findViewById(R.id.detail_threshold_field))
                    .setText(String.valueOf(contact.getThresholdDays()));
        }
    }

    /** Encouraging pill: the status shows as colour, never by name (design canvas). */
    private void renderMood(TextView pill, ConnectionStatus status) {
        int color = ContactTexts.textColor(requireContext(), status);
        int dot = ContextCompat.getColor(requireContext(), ConnectionStatusColorHelper.of(status));
        pill.setText(StatusCopy.mood(status));
        pill.setTextColor(color);
        pill.setBackgroundTintList(
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(dot, PILL_ALPHA)));
        pill.setCompoundDrawableTintList(ColorStateList.valueOf(dot));
    }

    /**
     * Saved channels as tiles with the date of the last talk there ("Telegram · вчера"); one
     * outlined "+ канал" button opens the sheet with the missing ones (verdict C, item 13).
     */
    private void renderChannels(View view, List<ContactChannel> channels) {
        shownChannels = channels == null ? List.of() : channels;
        LinearLayout list = view.findViewById(R.id.detail_channels_list);
        list.removeAllViews();
        Set<ChannelType> missing = EnumSet.allOf(ChannelType.class);
        long now = System.currentTimeMillis();
        for (ContactChannel channel : shownChannels) {
            TextView tile =
                    DetailRows.channelTile(
                            requireContext(),
                            channel,
                            list.getChildCount() == 0,
                            DetailRows.lastTalk(
                                    requireContext(), shownHistory, channel.getType(), now));
            tile.setOnClickListener(v -> openChannel(channel));
            tile.setOnLongClickListener(
                    v -> {
                        showChannelMenu(tile, channel);
                        return true;
                    });
            list.addView(tile);
            missing.remove(channel.getType());
        }
        list.setVisibility(shownChannels.isEmpty() ? View.GONE : View.VISIBLE);
        View add = view.findViewById(R.id.detail_add_channel);
        add.setVisibility(missing.isEmpty() ? View.GONE : View.VISIBLE);
        add.setOnClickListener(
                v -> AddChannelSheet.show(requireContext(), missing, this::saveChannel));
    }

    private void saveChannel(ChannelType type, String handle) {
        container
                .getContactChannelRepository()
                .insertChannel(
                        ContactChannel.create(contactId, type, handle),
                        new ContactRepository.CallbackWrite() {
                            @Override
                            public void onSuccess() {
                                toast(getString(R.string.detail_channel_added));
                            }

                            @Override
                            public void onError(Exception e) {
                                toast(getString(R.string.detail_channel_error));
                            }
                        });
    }

    private void renderNotes(View view, List<Note> notes) {
        Note hint = DetailRows.hintNote(notes, System.currentTimeMillis());
        view.findViewById(R.id.detail_note_hint_card)
                .setVisibility(hint == null ? View.GONE : View.VISIBLE);
        if (hint != null) {
            ((TextView) view.findViewById(R.id.detail_note_hint_text)).setText(hint.getTitle());
        }
        LinearLayout list = view.findViewById(R.id.detail_notes_list);
        list.removeAllViews();
        if (notes == null || notes.isEmpty()) {
            TextView empty = row(getString(R.string.there_is_no_notes_yet_message));
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary_text));
            empty.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, EMPTY_NOTES_SP);
            list.addView(empty);
            return;
        }
        for (Note note : notes) {
            View row = DetailRows.noteCard(requireContext(), note);
            row.setOnClickListener(v -> startEditing(view, note));
            View more = row.findViewWithTag(DetailRows.MORE_TAG);
            more.setOnClickListener(v -> showNoteMenu(view, more, note));
            list.addView(row);
        }
    }

    private void renderHistory(View view, List<Interaction> history) {
        LinearLayout list = view.findViewById(R.id.detail_history_list);
        list.removeAllViews();
        if (history == null || history.isEmpty()) {
            list.addView(row(getString(R.string.history_start)));
            shownHistory = List.of();
            return;
        }
        long now = System.currentTimeMillis();
        for (int i = 0; i < history.size(); i++) {
            list.addView(DetailRows.historyRow(requireContext(), history.get(i), i == 0, now));
        }
        shownHistory = history;
        renderChannels(view, shownChannels);
    }

    private void logInteraction(View view) {
        View button = view.findViewById(R.id.detail_log_button);
        button.setEnabled(false);
        ((StatusRingView) view.findViewById(R.id.detail_avatar)).warmUp();
        EditText comment = view.findViewById(R.id.detail_comment_field);
        TalkLogger.log(
                this,
                null,
                contactId,
                previousLast(),
                contactName(),
                null,
                comment.getText().toString(),
                () -> {
                    comment.setText("");
                    button.setEnabled(true);
                },
                () -> button.setEnabled(true));
    }

    private long previousLast() {
        return contact == null ? 0L : contact.getLastInteraction();
    }

    private String contactName() {
        return contact == null ? "" : contact.getName();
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
                .setPositiveButton(
                        R.string.channel_did_talk_yes, (dialog, which) -> logWith(channel))
                .show();
    }

    private void logWith(ChannelType channel) {
        TalkLogger.log(
                this, null, contactId, previousLast(), contactName(), channel, null, null, null);
    }

    /** "⋯" of a note: edit or delete (with "Вернуть" in the Snackbar). */
    private void showNoteMenu(View view, View anchor, Note note) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add(0, MENU_EDIT, 0, R.string.menu_edit);
        menu.getMenu().add(0, MENU_DELETE, 1, R.string.menu_delete);
        menu.setOnMenuItemClickListener(
                item -> {
                    if (item.getItemId() == MENU_EDIT) startEditing(view, note);
                    else deleteNote(note);
                    return true;
                });
        menu.show();
    }

    /** Long press on a channel tile: change the number / nick or delete the channel. */
    private void showChannelMenu(View anchor, ContactChannel channel) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add(0, MENU_EDIT, 0, R.string.menu_edit);
        menu.getMenu().add(0, MENU_DELETE, 1, R.string.menu_delete);
        menu.setOnMenuItemClickListener(
                item -> {
                    if (item.getItemId() == MENU_EDIT) editChannel(channel);
                    else confirmDeleteChannel(channel);
                    return true;
                });
        menu.show();
    }

    private void editChannel(ContactChannel channel) {
        EditText input = new EditText(requireContext());
        input.setText(channel.getHandle());
        input.setSingleLine(true);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(channelLabel(channel.getType()))
                .setView(input)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(
                        R.string.detail_save_button,
                        (dialog, which) -> {
                            String handle = input.getText().toString().trim();
                            if (handle.isEmpty() || handle.equals(channel.getHandle())) return;
                            deleteChannel(channel, () -> saveChannel(channel.getType(), handle));
                        })
                .show();
    }

    private void confirmDeleteChannel(ContactChannel channel) {
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(getString(R.string.channel_delete_confirm, getString(channelLabel(channel.getType()))))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(
                        R.string.menu_delete,
                        (dialog, which) ->
                                deleteChannel(channel, () -> toast(getString(R.string.channel_deleted))))
                .show();
    }

    private void deleteChannel(ContactChannel channel, Runnable then) {
        container
                .getContactChannelRepository()
                .deleteChannelById(
                        channel.getId(),
                        new ContactRepository.CallbackWrite() {
                            @Override
                            public void onSuccess() {
                                then.run();
                            }

                            @Override
                            public void onError(Exception e) {
                                toast(getString(R.string.detail_channel_error));
                            }
                        });
    }

    private void startEditing(View view, Note note) {
        editedNote = note;
        view.findViewById(R.id.detail_note_input_row).setVisibility(View.VISIBLE);
        ((EditText) view.findViewById(R.id.detail_note_field)).setText(note.getTitle());
    }

    /**
     * Date picker from today on; the reminder fires at 10:00 of the chosen day, or at the next
     * whole hour when that has passed today. "Напомню …" shows only after the note is saved.
     */
    private void pickReminder(View view) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog =
                new DatePickerDialog(
                        requireContext(),
                        (picker, year, month, day) -> {
                            long at =
                                    ReminderScheduler.noteReminderAt(
                                            year,
                                            month,
                                            day,
                                            System.currentTimeMillis(),
                                            TimeZone.getDefault());
                            saveNote(
                                    view,
                                    at,
                                    getString(
                                            R.string.detail_note_reminder_set,
                                            DateFormat.format("dd.MM.yyyy HH:mm", at)));
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void saveNote(View view, long reminderAt) {
        saveNote(view, reminderAt, null);
    }

    private void saveNote(View view, long reminderAt, @Nullable String savedMessage) {
        EditText field = view.findViewById(R.id.detail_note_field);
        SaveNoteUseCase.Listener listener =
                new SaveNoteUseCase.Listener() {
                    @Override
                    public void onSaved() {
                        if (!isAdded()) return;
                        field.setText("");
                        editedNote = null;
                        if (savedMessage != null) toast(savedMessage);
                    }

                    @Override
                    public void onFailed(String error) {
                        toast(error);
                    }
                };
        String title = field.getText().toString();
        if (editedNote != null) {
            long date = reminderAt == NO_DATE ? editedNote.getNotificationDate() : reminderAt;
            container.saveNoteUseCase().edit(editedNote, title, date, listener);
        } else {
            long date = reminderAt == NO_DATE ? SaveNoteUseCase.NO_REMINDER : reminderAt;
            container.saveNoteUseCase().create(contactId, title, date, listener);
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
                                if (getActivity() == null) return;
                                Feedback.showAction(
                                        requireActivity().findViewById(android.R.id.content),
                                        getString(R.string.detail_note_deleted_message),
                                        R.string.note_restore,
                                        () -> restoreNote(note));
                            }

                            @Override
                            public void onFailed(String error) {
                                toast(error);
                            }
                        });
    }

    /** "Вернуть": the same note back, with its reminder if it is still ahead. */
    private void restoreNote(Note note) {
        Context app = requireContext().getApplicationContext();
        container
                .getNoteRepository()
                .insertNote(
                        note,
                        new ContactRepository.CallbackWrite() {
                            @Override
                            public void onSuccess() {
                                ReminderScheduler.scheduleNote(app, note, System.currentTimeMillis());
                            }

                            @Override
                            public void onError(Exception e) {
                                toast(getString(R.string.note_restore_failed));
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

    /** Snackbar on the activity content, so it also survives leaving this screen. */
    private void toast(String text) {
        if (getActivity() == null) return;
        Feedback.show(requireActivity().findViewById(android.R.id.content), text);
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
