package com.example.keepthem.frontend.contact_detail;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.ContactTexts;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.frontend.helpers.RingArc;
import com.example.keepthem.frontend.helpers.StatusCopy;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.example.keepthem.frontend.helpers.StatusTheme;
import com.example.keepthem.frontend.helpers.TalkLogger;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.usecase.contact.UpdateContactUseCase;
import com.example.keepthem.usecase.interaction.LogInteractionUseCase;
import com.example.keepthem.usecase.note.SaveNoteUseCase;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Calendar;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;

/**
 * Contact card of redesign W (spec, screen 4; nav_graph destination {@code contactDetail}, argument
 * {@link #ARG_CONTACT_ID}). The whole screen is in the status colour ({@link StatusTheme}, {@link
 * CardHaze}); "Мы пообщались" closes the ring, flows every colour to HOT in 450 ms and turns into
 * "Кольцо закрыто. Отлично! · Отменить". Coming back from a channel tile asks "Поговорили?" ({@link
 * TalkedSheet}).
 */
public class ContactDetailFragment extends Fragment {

    public static final String ARG_CONTACT_ID = "contactId";
    private static final long NO_DATE = -1L;
    private static final String STATE_PENDING_CHANNEL = "pendingChannel";
    private static final String STATE_PENDING_AT = "pendingAt";
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final long FLOW_MS = 450L;
    private static final int MENU_EDIT = 1;
    private static final int MENU_DELETE = 2;
    private static final int EMPTY_NOTES_SP = 15;
    private static final float TOP_SCRIM_SCROLL_DP = 24f;
    private static final int ALPHA_MAX = 255;

    private AppContainer container;
    private UUID contactId;
    private Contact contact;
    private ContactDetailViewModel.Header header;
    private Note editedNote;
    private List<ContactChannel> shownChannels = List.of();
    private List<Interaction> shownHistory = List.of();

    @Nullable private ConnectionStatus shownStatus;
    private StatusTheme theme;
    private CardHaze haze;
    @Nullable private ValueAnimator flow;

    /** After "Мы пообщались": the plate with "Отменить" stays in place of the button. */
    private boolean justClosed;

    @Nullable private Interaction logged;
    private long lastBeforeLog;

    /** Channel opened from this screen and when; asked about when the user comes back. */
    @Nullable private ChannelType pendingChannel;

    private long pendingAt;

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
            pendingAt = savedInstanceState.getLong(STATE_PENDING_AT);
        }
        container = AppContainer.from(requireContext());
        contactId = UUID.fromString(requireArguments().getString(ARG_CONTACT_ID));
        haze =
                new CardHaze(
                        getResources().getDisplayMetrics().density,
                        ContextCompat.getColor(requireContext(), R.color.background));
        view.setBackground(haze);
        keepBelowSystemBars(view);
        followRing(view);

        ContactDetailViewModel viewModel =
                new ViewModelProvider(this, container.contactDetailViewModelFactory(contactId))
                        .get(ContactDetailViewModel.class);
        viewModel.getHeader().observe(getViewLifecycleOwner(), h -> renderHeader(view, h));
        viewModel
                .getChannels()
                .observe(getViewLifecycleOwner(), list -> renderChannels(view, list));
        viewModel.getNotes().observe(getViewLifecycleOwner(), list -> renderNotes(view, list));
        viewModel.getHistory().observe(getViewLifecycleOwner(), list -> renderHistory(view, list));

        view.findViewById(R.id.detail_log_button).setOnClickListener(v -> closeRing(view, null));
        view.findViewById(R.id.detail_closed_undo).setOnClickListener(v -> undo(view));
        view.findViewById(R.id.detail_note_save_button)
                .setOnClickListener(v -> saveNote(view, NO_DATE));
        view.findViewById(R.id.detail_note_remind_button)
                .setOnClickListener(v -> pickReminder(view));
        view.findViewById(R.id.detail_back_button)
                .setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        View more = view.findViewById(R.id.detail_more_button);
        more.setOnClickListener(v -> showCardMenu(more));
        view.findViewById(R.id.detail_notes_add)
                .setOnClickListener(v -> toggle(view.findViewById(R.id.detail_note_input_row)));
    }

    /**
     * Edge-to-edge: the pinned top bar and the start of the content sit below the status bar, the
     * button sits above the nav bar.
     */
    private static void keepBelowSystemBars(View root) {
        View top = root.findViewById(R.id.detail_top_bar);
        View content = root.findViewById(R.id.detail_content);
        View bottom = root.findViewById(R.id.detail_bottom);
        View scroll = root.findViewById(R.id.detail_scroll);
        int topPad = top.getPaddingTop();
        int bottomPad = bottom.getPaddingBottom();
        int scrollPad = scroll.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    top.setPadding(
                            top.getPaddingLeft(),
                            topPad + bars.top,
                            top.getPaddingRight(),
                            top.getPaddingBottom());
                    content.setPadding(0, bars.top, 0, 0);
                    bottom.setPadding(
                            bottom.getPaddingLeft(),
                            bottom.getPaddingTop(),
                            bottom.getPaddingRight(),
                            bottomPad + bars.bottom);
                    scroll.setPadding(0, 0, 0, scrollPad + bars.bottom);
                    return insets;
                });
        ViewCompat.requestApplyInsets(root);
    }

    /**
     * The haze stays centred on the ring while the card scrolls; the scrim under the pinned top bar
     * fades in over the first {@link #TOP_SCRIM_SCROLL_DP} of scroll.
     */
    private void followRing(View root) {
        ScrollView scroll = root.findViewById(R.id.detail_scroll);
        View ring = root.findViewById(R.id.detail_avatar);
        Drawable scrim = root.findViewById(R.id.detail_top_bar).getBackground().mutate();
        float scrimSpan = TOP_SCRIM_SCROLL_DP * getResources().getDisplayMetrics().density;
        Runnable place =
                () -> {
                    haze.setCenter(
                            root.getWidth() / 2f,
                            ring.getY() + ring.getHeight() / 2f - scroll.getScrollY());
                    float shown = Math.min(1f, scroll.getScrollY() / scrimSpan);
                    scrim.setAlpha(Math.round(shown * ALPHA_MAX));
                };
        scrim.setAlpha(0);
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> place.run());
        ring.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> place.run());
    }

    private static void toggle(View section) {
        section.setVisibility(section.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingChannel != null) {
            outState.putString(STATE_PENDING_CHANNEL, pendingChannel.name());
            outState.putLong(STATE_PENDING_AT, pendingAt);
        }
    }

    @Override
    public void onDestroyView() {
        if (flow != null) flow.cancel();
        flow = null;
        super.onDestroyView();
    }

    private void renderHeader(View view, ContactDetailViewModel.Header next) {
        if (next == null) return;
        header = next;
        contact = next.contact;
        long daysSince = daysSince();
        StatusRingView ring = view.findViewById(R.id.detail_avatar);
        ring.setInitial(contact.getName());
        ring.setStatus(next.status, daysSince, contact.getThresholdDays());
        ((TextView) view.findViewById(R.id.detail_name)).setText(contact.getName());
        ((TextView) view.findViewById(R.id.detail_status)).setText(StatusCopy.label(next.status));
        ((TextView) view.findViewById(R.id.detail_rhythm))
                .setText(
                        getString(
                                R.string.w_card_rhythm,
                                Rhythm.text(requireContext(), contact.getThresholdDays()),
                                lastTalkDate(daysSince)));
        flowTo(view, next.status);
        updateBottom(view);
    }

    private long daysSince() {
        return Math.max(0, (System.currentTimeMillis() - contact.getLastInteraction()) / DAY_MS);
    }

    /** "сегодня", "вчера" or "6 октября" (with the year when it is not this year). */
    private String lastTalkDate(long daysSince) {
        if (daysSince <= 1) return ContactTexts.daysAgo(requireContext(), daysSince);
        long at = contact.getLastInteraction();
        boolean thisYear = DetailRows.sameYear(at, System.currentTimeMillis());
        return DetailRows.ruDate(thisYear ? "d MMMM" : "d MMMM yyyy", at);
    }

    /** First status: painted at once; a new one: every colour flows to it in 450 ms. */
    private void flowTo(View view, ConnectionStatus status) {
        if (status == shownStatus) return;
        StatusTheme target = StatusTheme.of(requireContext(), status);
        StatusTheme from = theme;
        shownStatus = status;
        if (flow != null) flow.cancel();
        if (from == null || !ValueAnimator.areAnimatorsEnabled()) {
            applyTheme(view, target);
            return;
        }
        ArgbEvaluator argb = new ArgbEvaluator();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(FLOW_MS);
        animator.setInterpolator(new PathInterpolator(0.2f, 0.8f, 0.2f, 1f));
        animator.addUpdateListener(
                a -> {
                    float t = (float) a.getAnimatedValue();
                    applyTheme(
                            view,
                            StatusTheme.from(
                                    (int) argb.evaluate(t, from.ring, target.ring),
                                    (int) argb.evaluate(t, from.text, target.text)));
                });
        flow = animator;
        animator.start();
    }

    private void applyTheme(View view, StatusTheme next) {
        theme = next;
        haze.setColors(next.tint, next.haze);
        TextView pill = view.findViewById(R.id.detail_status);
        pill.setTextColor(next.text);
        pill.setBackgroundTintList(ColorStateList.valueOf(next.pill));
        pill.setCompoundDrawableTintList(ColorStateList.valueOf(next.ring));
        ((TextView) view.findViewById(R.id.detail_notes_add)).setTextColor(next.text);
        ((TextView) view.findViewById(R.id.detail_note_save_button)).setTextColor(next.text);
        ((TextView) view.findViewById(R.id.detail_note_remind_button)).setTextColor(next.text);
        DetailRows.paint(view.findViewById(R.id.detail_channels_grid), next);
        DetailRows.paint(view.findViewById(R.id.detail_notes_list), next);
    }

    /**
     * "Мы пообщались" at any status (Designer 2026-10-28); right after closing an open ring the
     * plate with "Отменить" takes its place.
     */
    private void updateBottom(View view) {
        View button = view.findViewById(R.id.detail_log_button);
        View plate = view.findViewById(R.id.detail_closed_plate);
        plate.setVisibility(justClosed ? View.VISIBLE : View.GONE);
        button.setVisibility(justClosed ? View.GONE : View.VISIBLE);
        button.setEnabled(true);
    }

    /**
     * "Мы пообщались" (or "Да, поговорили" with its channel): an open ring closes and the screen
     * flows to HOT first, then the talk is saved; a closed ring just logs one more talk.
     */
    private void closeRing(View view, @Nullable ChannelType channel) {
        if (contact == null) return;
        if (shownStatus == null || RingArc.isClosed(shownStatus)) {
            TalkLogger.log(
                    this,
                    null,
                    contactId,
                    contact.getLastInteraction(),
                    contact.getName(),
                    channel,
                    null,
                    null,
                    null);
            return;
        }
        view.findViewById(R.id.detail_log_button).setEnabled(false);
        ((StatusRingView) view.findViewById(R.id.detail_avatar)).animateClose();
        justClosed = true;
        flowTo(view, ConnectionStatus.HOT);
        updateBottom(view);
        lastBeforeLog = contact.getLastInteraction();
        view.postDelayed(() -> save(view, channel), StatusRingView.CLOSE_MS);
    }

    private void save(View view, @Nullable ChannelType channel) {
        if (!isAdded()) return;
        logged =
                container
                        .logInteractionUseCase()
                        .execute(
                                contactId,
                                channel,
                                null,
                                new LogInteractionUseCase.Listener() {
                                    @Override
                                    public void onLogged() {}

                                    @Override
                                    public void onFailed(String error) {
                                        logged = null;
                                        rollBack(view);
                                        toast(error);
                                    }
                                });
    }

    /** "Отменить" on the plate: the talk is deleted and the card flows back. */
    private void undo(View view) {
        Interaction saved = logged;
        if (saved == null) return;
        container
                .logInteractionUseCase()
                .undo(
                        saved,
                        lastBeforeLog,
                        new LogInteractionUseCase.Listener() {
                            @Override
                            public void onLogged() {
                                logged = null;
                                rollBack(view);
                            }

                            @Override
                            public void onFailed(String error) {
                                toast(error);
                            }
                        });
    }

    /** Back to the status the data says: the ring is reset and the colours flow back to it. */
    private void rollBack(View view) {
        if (!isAdded()) return;
        justClosed = false;
        if (header != null) renderHeader(view, header);
        updateBottom(view);
    }

    /**
     * Saved channels as tiles, three in a row, with the date of the last talk there; the last,
     * dashed tile opens the sheet with the channels not saved yet.
     */
    private void renderChannels(View view, List<ContactChannel> channels) {
        shownChannels = channels == null ? List.of() : channels;
        GridLayout grid = view.findViewById(R.id.detail_channels_grid);
        grid.removeAllViews();
        Set<ChannelType> missing = EnumSet.allOf(ChannelType.class);
        long now = System.currentTimeMillis();
        for (ContactChannel channel : shownChannels) {
            String when =
                    DetailRows.lastTalk(requireContext(), shownHistory, channel.getType(), now);
            View tile = DetailRows.channelTile(requireContext(), channel, when);
            tile.setOnClickListener(v -> openChannel(channel));
            tile.setOnLongClickListener(
                    v -> {
                        showChannelMenu(tile, channel);
                        return true;
                    });
            grid.addView(tile);
            missing.remove(channel.getType());
        }
        if (!missing.isEmpty()) {
            View add = DetailRows.addChannelTile(requireContext());
            add.setOnClickListener(
                    v -> AddChannelSheet.show(requireContext(), missing, this::saveChannel));
            grid.addView(add);
        }
        if (theme != null) DetailRows.paint(grid, theme);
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
            View card = DetailRows.noteCard(requireContext(), note);
            card.setOnClickListener(v -> startEditing(view, note));
            View more = card.findViewWithTag(DetailRows.MORE_TAG);
            more.setOnClickListener(v -> showNoteMenu(view, more, note));
            list.addView(card);
        }
        if (theme != null) DetailRows.paint(list, theme);
    }

    private void renderHistory(View view, List<Interaction> history) {
        LinearLayout list = view.findViewById(R.id.detail_history_list);
        list.removeAllViews();
        if (history == null || history.isEmpty()) {
            list.addView(row(getString(R.string.history_start)));
            shownHistory = List.of();
        } else {
            long now = System.currentTimeMillis();
            for (int i = 0; i < history.size(); i++) {
                list.addView(DetailRows.historyRow(requireContext(), history.get(i), i == 0, now));
            }
            shownHistory = history;
        }
        renderChannels(view, shownChannels);
    }

    /** Opens the channel app; "Поговорили?" comes when the user is back (a meeting asks now). */
    private void openChannel(ContactChannel channel) {
        if (channel.getType() == ChannelType.MEET) {
            askDidTalk(channel.getType());
            return;
        }
        if (ChannelLauncher.open(requireContext(), channel)) {
            pendingChannel = channel.getType();
            pendingAt = System.currentTimeMillis();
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
        if (TalkedSheet.shouldAsk(pendingAt, System.currentTimeMillis())) askDidTalk(channel);
    }

    private void askDidTalk(ChannelType channel) {
        if (contact == null || shownStatus == null) return;
        TalkedSheet.show(
                requireContext(),
                contact.getName(),
                shownStatus,
                daysSince(),
                contact.getThresholdDays(),
                channel,
                () -> {
                    if (getView() != null) closeRing(getView(), channel);
                });
    }

    /** ⋮ of the card: "Изменить" opens the edit sheet, "Удалить" asks first. */
    private void showCardMenu(View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add(0, MENU_EDIT, 0, R.string.menu_edit);
        menu.getMenu().add(0, MENU_DELETE, 1, R.string.menu_delete);
        menu.setOnMenuItemClickListener(
                item -> {
                    if (item.getItemId() == MENU_EDIT) editContact();
                    else confirmDelete();
                    return true;
                });
        menu.show();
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
                .setMessage(
                        getString(
                                R.string.channel_delete_confirm,
                                getString(channelLabel(channel.getType()))))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(
                        R.string.menu_delete,
                        (dialog, which) ->
                                deleteChannel(
                                        channel, () -> toast(getString(R.string.channel_deleted))))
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
                                            DetailRows.ruDate("d MMMM, HH:mm", at)));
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
                                ReminderScheduler.scheduleNote(
                                        app, note, System.currentTimeMillis());
                            }

                            @Override
                            public void onError(Exception e) {
                                toast(getString(R.string.note_restore_failed));
                            }
                        });
    }

    /** ⋮ → "Изменить": the edit sheet (thread 4 of redesign W replaces it with sheet 6). */
    private void editContact() {
        if (contact == null) return;
        EditContactSheet.show(
                requireContext(),
                contact,
                new EditContactSheet.Listener() {
                    @Override
                    public void onSave(String name, String days, Runnable close) {
                        saveContact(name, days, close);
                    }

                    @Override
                    public void onDelete() {
                        confirmDelete();
                    }
                });
    }

    private void saveContact(String name, String days, Runnable close) {
        if (contact == null) return;
        container
                .updateContactUseCase()
                .update(
                        contact,
                        name,
                        days,
                        new UpdateContactUseCase.Listener() {
                            @Override
                            public void onDone() {
                                close.run();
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
