package com.example.keepthem.backend.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.data.InteractionEntity;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.testutil.DirectExecutorService;
import com.example.keepthem.testutil.FakeContactDao;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;

public class ContactRepositoryTest {

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private FakeContactDao dao;
    private QueuedExecutor main;
    private ContactRepository repository;

    @Before
    public void setUp() {
        dao = new FakeContactDao();
        main = new QueuedExecutor();
        repository = new ContactRepository(dao, new DirectExecutorService(), main);
    }

    @Test
    public void getAllContacts_deliversResultOnMainExecutor() {
        dao.entities.add(ContactMapper.toEntity(Contact.create("Anna", 7, 0L)));
        List<List<Contact>> results = new ArrayList<>();

        repository.getAllContacts(readCallback(results));

        assertTrue("onResult must not run on the IO thread", results.isEmpty());
        main.runAll();
        assertEquals(1, results.size());
        assertEquals("Anna", results.get(0).get(0).getName());
    }

    @Test
    public void getAllContacts_returnsEmptyListWhenDaoReturnsNull() {
        dao.entities = null;
        List<List<Contact>> results = new ArrayList<>();

        repository.getAllContacts(readCallback(results));
        main.runAll();

        assertNotNull(results.get(0));
        assertTrue(results.get(0).isEmpty());
    }

    @Test
    public void getContactById_deliversResultOnMainExecutor() {
        Contact contact = Contact.create("Boris", 10, 0L);
        dao.entities.add(ContactMapper.toEntity(contact));
        List<Contact> results = new ArrayList<>();

        repository.getContactById(contact.getId(), readCallback(results));

        assertTrue("onResult must not run on the IO thread", results.isEmpty());
        main.runAll();
        assertEquals(contact.getId(), results.get(0).getId());
    }

    @Test
    public void getContactById_deliversNullForUnknownId() {
        List<Contact> results = new ArrayList<>();

        repository.getContactById(UUID.randomUUID(), readCallback(results));
        main.runAll();

        assertEquals(1, results.size());
        assertNull(results.get(0));
    }

    @Test
    public void deleteContact_schedulesSingleIoTask() {
        CountingExecutorService io = new CountingExecutorService();
        ContactRepository repo = new ContactRepository(dao, io, main);
        Contact contact = Contact.create("Vera", 3, 0L);
        dao.entities.add(ContactMapper.toEntity(contact));

        repo.deleteContact(contact, noopWrite());

        assertEquals(1, io.submitted);
        assertTrue(dao.entities.isEmpty());
    }

    @Test
    public void observeAll_mapsEmittedEntitiesToDomainContacts() {
        Contact contact = Contact.create("Galina", 5, 0L);
        List<List<Contact>> emitted = new ArrayList<>();
        repository.observeAll().observeForever(emitted::add);

        dao.observed.setValue(List.of(ContactMapper.toEntity(contact)));

        assertEquals(1, emitted.size());
        assertEquals(contact.getId(), emitted.get(0).get(0).getId());
        assertEquals("Galina", emitted.get(0).get(0).getName());
    }

    @Test
    public void observeAll_emitsEmptyListWhenDaoEmitsNull() {
        List<List<Contact>> emitted = new ArrayList<>();
        repository.observeAll().observeForever(emitted::add);

        dao.observed.setValue(null);

        assertTrue(emitted.get(0).isEmpty());
    }

    @Test
    public void createContact_savesContactAndFirstInteractionAtLastInteraction() {
        Contact contact = Contact.create("Dina", 7, 5_000L);

        repository.createContact(contact, noopWrite());

        assertEquals(1, dao.entities.size());
        assertEquals(1, dao.interactions.size());
        InteractionEntity first = dao.interactions.get(0);
        assertEquals(contact.getId(), first.contactId);
        assertEquals(5_000L, first.timestamp);
        assertNull(first.channel);
        // Marked as the start of the history, not a talk (statistics skip it).
        assertEquals(Interaction.START_COMMENT, first.comment);
    }

    private static <R> ContactRepository.CallbackRead<R> readCallback(List<R> sink) {
        return new ContactRepository.CallbackRead<>() {
            @Override
            public void onResult(R result) {
                sink.add(result);
            }

            @Override
            public void onError(Exception e) {
                throw new AssertionError(e);
            }
        };
    }

    private static ContactRepository.CallbackWrite noopWrite() {
        return new ContactRepository.CallbackWrite() {
            @Override
            public void onSuccess() {}

            @Override
            public void onError(Exception e) {
                throw new AssertionError(e);
            }
        };
    }

    /** Collects posted tasks so a test can check what runs "on main". */
    private static final class QueuedExecutor implements Executor {
        private final List<Runnable> tasks = new ArrayList<>();

        @Override
        public void execute(Runnable command) {
            tasks.add(command);
        }

        void runAll() {
            List<Runnable> pending = new ArrayList<>(tasks);
            tasks.clear();
            for (Runnable task : pending) task.run();
        }
    }

    private static final class CountingExecutorService extends DirectExecutorService {
        private int submitted;

        @Override
        public void execute(Runnable command) {
            submitted++;
            super.execute(command);
        }
    }
}
