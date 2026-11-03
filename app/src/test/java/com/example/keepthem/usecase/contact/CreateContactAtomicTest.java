package com.example.keepthem.usecase.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.domain.Note;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CreateContactAtomicTest {
    private static final long NOW = 1_700_000_000_000L;
    private static final long DAY = 24L * 60L * 60L * 1000L;

    private final List<Contact> contacts = new ArrayList<>();
    private final List<Interaction> talks = new ArrayList<>();
    private final List<ContactChannel> channels = new ArrayList<>();
    private final List<Note> notes = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private int created;

    private final CreateContactUseCase.Listener listener =
            new CreateContactUseCase.Listener() {
                @Override
                public void onCreated() {
                    created++;
                }

                @Override
                public void onFailed(String error) {
                    errors.add(error);
                }
            };

    private CreateContactUseCase useCase(boolean failing) {
        return new CreateContactUseCase(
                (contact, firstTalk, ch, ns, callback) -> {
                    if (failing) {
                        callback.onError(new IllegalStateException("disk"));
                        return;
                    }
                    contacts.add(contact);
                    if (firstTalk != null) talks.add(firstTalk);
                    channels.addAll(ch);
                    notes.addAll(ns);
                    callback.onSuccess();
                },
                () -> NOW);
    }

    @Test
    public void weekAgo_startsCountdownAndHistoryThen() {
        useCase(false).execute("Anna", "7", NOW - 7 * DAY, Map.of(), List.of(), listener);

        assertEquals(1, created);
        assertEquals(NOW - 7 * DAY, contacts.get(0).getLastInteraction());
        assertEquals(NOW - 7 * DAY, talks.get(0).getTimestamp());
    }

    @Test
    public void unknown_countsFromNowWithoutATalkInHistory() {
        useCase(false)
                .execute(
                        "Anna",
                        "7",
                        CreateContactUseCase.LAST_TALK_UNKNOWN,
                        Map.of(ChannelType.CALL, "+7900"),
                        List.of(CreateContactUseCase.NoteDraft.of("день рождения")),
                        listener);

        assertEquals(NOW, contacts.get(0).getLastInteraction());
        assertEquals(0, talks.size());
        assertEquals(1, channels.size());
        assertEquals(1, notes.size());
    }

    @Test
    public void noteFromTheForm_keepsItsReminder_blankOnesSkipped() {
        useCase(false)
                .execute(
                        "Anna",
                        "7",
                        NOW,
                        Map.of(),
                        List.of(
                                new CreateContactUseCase.NoteDraft("  подарок  ", NOW + DAY),
                                CreateContactUseCase.NoteDraft.of(" ")),
                        listener);

        assertEquals(1, notes.size());
        assertEquals("подарок", notes.get(0).getTitle());
        assertEquals(NOW + DAY, notes.get(0).getNotificationDate());
    }

    @Test
    public void failure_writesNothingAndReportsSaveError() {
        useCase(true).execute("Anna", "7", NOW, Map.of(), List.of(), listener);

        assertEquals(List.of(CreateContactUseCase.SAVE_ERROR), errors);
        assertEquals(0, contacts.size());
    }

    @Test
    public void created_reportsTheNewContactsId() {
        List<UUID> ids = new ArrayList<>();
        CreateContactUseCase.Listener withId =
                new CreateContactUseCase.Listener() {
                    @Override
                    public void onCreated() {}

                    @Override
                    public void onCreated(UUID contactId) {
                        ids.add(contactId);
                    }

                    @Override
                    public void onFailed(String error) {
                        errors.add(error);
                    }
                };

        useCase(false)
                .execute(
                        "Anna",
                        "7",
                        CreateContactUseCase.LAST_TALK_UNKNOWN,
                        Map.of(),
                        List.of(),
                        withId);

        assertEquals(List.of(contacts.get(0).getId()), ids);
    }

    @Test
    public void futureDateIsClampedToNow() {
        useCase(false).execute("Anna", "7", NOW + DAY, Map.of(), List.of(), listener);

        assertEquals(NOW, contacts.get(0).getLastInteraction());
        assertTrue(errors.isEmpty());
    }
}
