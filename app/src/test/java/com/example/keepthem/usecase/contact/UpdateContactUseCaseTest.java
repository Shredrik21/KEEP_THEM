package com.example.keepthem.usecase.contact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.testutil.DirectExecutorService;
import com.example.keepthem.testutil.FakeContactDao;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class UpdateContactUseCaseTest {
    private final FakeContactDao dao = new FakeContactDao();
    private final List<String> errors = new ArrayList<>();
    private int done;
    private UpdateContactUseCase useCase;
    private Contact anna;

    private final UpdateContactUseCase.Listener listener =
            new UpdateContactUseCase.Listener() {
                @Override
                public void onDone() {
                    done++;
                }

                @Override
                public void onFailed(String error) {
                    errors.add(error);
                }
            };

    @Before
    public void setUp() {
        anna = Contact.create("Anna", 7, 1_000L);
        dao.entities.add(ContactMapper.toEntity(anna));
        useCase =
                new UpdateContactUseCase(
                        new ContactRepository(dao, new DirectExecutorService(), Runnable::run));
    }

    @Test
    public void update_changesNameAndLimitKeepingLastInteraction() {
        useCase.update(anna, "Anna K", "14", listener);

        assertEquals(1, done);
        ContactEntity saved = dao.entities.get(0);
        assertEquals("Anna K", saved.name);
        assertEquals(14, saved.thresholdDays);
        assertEquals(1_000L, saved.lastInteraction);
    }

    @Test
    public void update_rejectsInvalidInput() {
        useCase.update(anna, "Anna", "0", listener);

        assertEquals(List.of(ContactInputValidator.THRESHOLD_DAYS_ERROR), errors);
        assertEquals(7, dao.entities.get(0).thresholdDays);
    }

    @Test
    public void delete_removesContact() {
        useCase.delete(anna, listener);

        assertEquals(1, done);
        assertTrue(dao.entities.isEmpty());
    }

    @Test
    public void delete_notifiesSoNoteRemindersAreCancelled() {
        List<java.util.UUID> deleted = new java.util.ArrayList<>();
        UpdateContactUseCase withHook =
                new UpdateContactUseCase(
                        new ContactRepository(dao, new DirectExecutorService(), Runnable::run),
                        deleted::add);

        withHook.delete(anna, listener);

        assertEquals(List.of(anna.getId()), deleted);
        assertEquals(1, done);
    }
}
