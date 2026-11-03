package com.example.keepthem.usecase.contact;

import android.util.Log;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

/**
 * Validates "add contact" form input and saves a new contact with the current time as last
 * interaction.
 */
public class CreateContactUseCase {

    public interface Listener {
        void onCreated();

        /** Same, with the new contact's id (the add sheet opens its card); calls onCreated(). */
        default void onCreated(UUID contactId) {
            onCreated();
        }

        void onFailed(String error);
    }

    /** Writes channels and notes of a just created contact. */
    public interface ExtrasWriter {
        void write(
                List<ContactChannel> channels,
                List<Note> notes,
                ContactRepository.CallbackWrite callback);
    }

    /**
     * Saves a new contact, its first talk (null when the user does not remember), channels and
     * notes in one transaction, so a failure leaves nothing behind and a retry makes no duplicate.
     */
    public interface AtomicStore {
        void create(
                Contact contact,
                Interaction firstTalk,
                List<ContactChannel> channels,
                List<Note> notes,
                ContactRepository.CallbackWrite callback);
    }

    /** A note typed in the add form: its text and reminder ({@code 0} for none). */
    public record NoteDraft(String title, long reminderAt) {
        public static NoteDraft of(String title) {
            return new NoteDraft(title, 0L);
        }
    }

    /** "Не помню": the countdown starts now, but no talk is written to the history. */
    public static final long LAST_TALK_UNKNOWN = -1L;

    public static final String SAVE_ERROR = "Не удалось сохранить контакт";
    public static final String EXTRAS_ERROR = "Контакт сохранён, но каналы или заметки — нет";
    public static final int HANDLE_MAX_LENGTH = 100;

    private static final String LOG_TAG = CreateContactUseCase.class.getSimpleName();
    private final ContactRepository contactRepository;
    private final LongSupplier clock;

    private final ExtrasWriter extrasWriter;
    private final AtomicStore atomicStore;

    public CreateContactUseCase(ContactRepository contactRepository, LongSupplier clock) {
        this(contactRepository, clock, null);
    }

    public CreateContactUseCase(AtomicStore atomicStore, LongSupplier clock) {
        this.contactRepository = null;
        this.clock = clock;
        this.extrasWriter = null;
        this.atomicStore = atomicStore;
    }

    public CreateContactUseCase(
            ContactRepository contactRepository, LongSupplier clock, ExtrasWriter extrasWriter) {
        this.atomicStore = null;
        this.contactRepository = contactRepository;
        this.clock = clock;
        this.extrasWriter = extrasWriter;
    }

    public void execute(String nameInput, String thresholdDaysInput, Listener listener) {
        execute(nameInput, thresholdDaysInput, Map.of(), List.of(), listener);
    }

    /**
     * Same as above plus channel handles (blank ones are skipped, long ones cut) and note titles
     * from the form, saved after the contact.
     */
    public void execute(
            String nameInput,
            String thresholdDaysInput,
            Map<ChannelType, String> handles,
            List<String> noteTitles,
            Listener listener) {
        List<NoteDraft> drafts = new ArrayList<>();
        for (String title : noteTitles) drafts.add(NoteDraft.of(title));
        execute(nameInput, thresholdDaysInput, clock.getAsLong(), handles, drafts, listener);
    }

    /**
     * {@code lastTalkAt} is when you last talked ("Сегодня", "Неделю назад", "Месяц назад") or
     * {@link #LAST_TALK_UNKNOWN}; the contact's countdown starts from it. Notes keep their
     * reminders.
     */
    public void execute(
            String nameInput,
            String thresholdDaysInput,
            long lastTalkAt,
            Map<ChannelType, String> handles,
            List<NoteDraft> noteTitles,
            Listener listener) {
        String error = ContactInputValidator.validate(nameInput, thresholdDaysInput);
        if (error != null) {
            Log.w(LOG_TAG, "Invalid contact input: " + error);
            listener.onFailed(error);
            return;
        }
        long now = clock.getAsLong();
        boolean unknown = lastTalkAt == LAST_TALK_UNKNOWN;
        Contact contact =
                Contact.create(
                        nameInput,
                        Integer.parseInt(thresholdDaysInput),
                        unknown ? now : Math.min(lastTalkAt, now));
        if (atomicStore != null) {
            Interaction firstTalk =
                    unknown
                            ? null
                            : Interaction.create(
                                    contact.getId(), contact.getLastInteraction(), null, null);
            atomicStore.create(
                    contact,
                    firstTalk,
                    channelsOf(contact, handles),
                    notesOf(contact, noteTitles),
                    new ContactRepository.CallbackWrite() {
                        @Override
                        public void onSuccess() {
                            listener.onCreated(contact.getId());
                        }

                        @Override
                        public void onError(Exception e) {
                            Log.e(LOG_TAG, "Не удалось сохранить контакт: " + nameInput, e);
                            listener.onFailed(SAVE_ERROR);
                        }
                    });
            return;
        }
        contactRepository.createContact(
                contact,
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        saveExtras(contact, handles, noteTitles, listener);
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(LOG_TAG, "Не удалось сохранить контакт: " + nameInput, e);
                        listener.onFailed(SAVE_ERROR);
                    }
                });
    }

    private void saveExtras(
            Contact contact,
            Map<ChannelType, String> handles,
            List<NoteDraft> noteTitles,
            Listener listener) {
        List<ContactChannel> channels = channelsOf(contact, handles);
        List<Note> notes = notesOf(contact, noteTitles);
        if (extrasWriter == null || (channels.isEmpty() && notes.isEmpty())) {
            listener.onCreated(contact.getId());
            return;
        }
        extrasWriter.write(
                channels,
                notes,
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        listener.onCreated(contact.getId());
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(LOG_TAG, "Не удалось сохранить каналы и заметки", e);
                        listener.onFailed(EXTRAS_ERROR);
                    }
                });
    }

    /** Blank handles are skipped, long ones cut. */
    private static List<ContactChannel> channelsOf(
            Contact contact, Map<ChannelType, String> handles) {
        List<ContactChannel> channels = new ArrayList<>();
        for (Map.Entry<ChannelType, String> entry : handles.entrySet()) {
            String handle = entry.getValue() == null ? "" : entry.getValue().trim();
            if (handle.isEmpty()) continue;
            if (handle.length() > HANDLE_MAX_LENGTH)
                handle = handle.substring(0, HANDLE_MAX_LENGTH);
            channels.add(ContactChannel.create(contact.getId(), entry.getKey(), handle));
        }
        return channels;
    }

    private static List<Note> notesOf(Contact contact, List<NoteDraft> drafts) {
        List<Note> notes = new ArrayList<>();
        for (NoteDraft draft : drafts) {
            String title = draft.title();
            if (title != null && !title.isBlank()) {
                notes.add(
                        Note.create(
                                contact.getId(),
                                title.trim(),
                                null,
                                Math.max(0L, draft.reminderAt())));
            }
        }
        return notes;
    }
}
