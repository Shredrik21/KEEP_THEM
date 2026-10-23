package com.example.keepthem.usecase.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.testutil.DirectExecutorService;
import com.example.keepthem.testutil.FakeContactDao;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class CreateContactUseCaseTest {
    private static final long NOW = 1_700_000_000_000L;

    private final RecordingListener listener = new RecordingListener();
    private FakeContactDao dao;

    @Before
    public void setUp() {
        dao = new FakeContactDao();
    }

    @Test
    public void execute_savesValidContactWithCurrentTime() {
        useCaseFor(dao).execute("Anna", "7", listener);

        assertEquals(1, listener.created);
        assertTrue(listener.errors.isEmpty());
        assertEquals(1, dao.entities.size());
        ContactEntity saved = dao.entities.get(0);
        assertEquals("Anna", saved.name);
        assertEquals(7, saved.thresholdDays);
        assertEquals(NOW, saved.lastInteraction);
    }

    @Test
    public void execute_reportsValidationErrorAndSavesNothing() {
        useCaseFor(dao).execute("A", "7", listener);

        assertEquals(List.of(ContactInputValidator.NAME_ERROR), listener.errors);
        assertEquals(0, listener.created);
        assertTrue(dao.entities.isEmpty());
    }

    @Test
    public void execute_reportsSaveErrorWhenRepositoryFails() {
        FakeContactDao failingDao = new FakeContactDao() {
            @Override
            public void insertContact(ContactEntity contactEntity) {
                throw new IllegalStateException("disk full");
            }
        };

        useCaseFor(failingDao).execute("Anna", "7", listener);

        assertEquals(List.of(CreateContactUseCase.SAVE_ERROR), listener.errors);
        assertEquals(0, listener.created);
    }

    private static CreateContactUseCase useCaseFor(FakeContactDao dao) {
        ContactRepository repository =
                new ContactRepository(dao, new DirectExecutorService(), Runnable::run);
        return new CreateContactUseCase(repository, () -> NOW);
    }

    private static final class RecordingListener implements CreateContactUseCase.Listener {
        private final List<String> errors = new ArrayList<>();
        private int created;

        @Override
        public void onCreated() {
            created++;
        }

        @Override
        public void onFailed(String error) {
            errors.add(error);
        }
    }
}
