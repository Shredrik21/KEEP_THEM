package com.example.keepthem.usecase.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.testutil.DirectExecutorService;
import com.example.keepthem.testutil.FakeContactDao;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.Test;

public class CreateContactExtrasTest {
    private final FakeContactDao dao = new FakeContactDao();
    private final List<ContactChannel> channels = new ArrayList<>();
    private final List<Note> notes = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private int created;

    private final CreateContactUseCase.Listener listener = new CreateContactUseCase.Listener() {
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
                new ContactRepository(dao, new DirectExecutorService(), Runnable::run),
                () -> 1_000L,
                (c, n, cb) -> {
                    if (failing) {
                        cb.onError(new IllegalStateException("io"));
                        return;
                    }
                    channels.addAll(c);
                    notes.addAll(n);
                    cb.onSuccess();
                });
    }

    @Test
    public void execute_savesNonBlankChannelsAndNotesForNewContact() {
        Map<ChannelType, String> handles = new EnumMap<>(ChannelType.class);
        handles.put(ChannelType.TELEGRAM, " @anna ");
        handles.put(ChannelType.VK, "  ");

        useCase(false).execute("Anna", "7", handles, List.of("день рождения", " "), listener);

        assertEquals(1, created);
        UUID id = dao.entities.get(0).id;
        assertEquals(1, channels.size());
        assertEquals("@anna", channels.get(0).getHandle());
        assertEquals(id, channels.get(0).getContactId());
        assertEquals(1, notes.size());
        assertEquals(id, notes.get(0).getContactId());
    }

    @Test
    public void execute_withoutExtrasDoesNotCallWriter() {
        useCase(true).execute("Anna", "7", Map.of(), List.of(), listener);

        assertEquals(1, created);
        assertTrue(errors.isEmpty());
    }

    @Test
    public void execute_reportsExtrasError() {
        useCase(true).execute("Anna", "7", Map.of(ChannelType.CALL, "+7900"), List.of(), listener);

        assertEquals(List.of(CreateContactUseCase.EXTRAS_ERROR), errors);
        assertEquals(1, dao.entities.size());
    }
}
