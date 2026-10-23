package com.example.keepthem.backend.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.data.ContactDao;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.contact.data.ContactMapper;
import com.example.keepthem.backend.contact.domain.Contact;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;

public class ContactRepositoryTest {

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

    /** Runs IO tasks synchronously on the calling thread. */
    private static class DirectExecutorService extends AbstractExecutorService {
        private boolean shutdown;

        @Override
        public void execute(Runnable command) {
            command.run();
        }

        @Override
        public void shutdown() {
            shutdown = true;
        }

        @Override
        public List<Runnable> shutdownNow() {
            shutdown = true;
            return new ArrayList<>();
        }

        @Override
        public boolean isShutdown() {
            return shutdown;
        }

        @Override
        public boolean isTerminated() {
            return shutdown;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return true;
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

    private static final class FakeContactDao implements ContactDao {
        List<ContactEntity> entities = new ArrayList<>();

        @Override
        public List<ContactEntity> getAllContacts() {
            return entities;
        }

        @Override
        public ContactEntity getContactById(UUID id) {
            for (ContactEntity entity : entities) {
                if (entity.id.equals(id)) return entity;
            }
            return null;
        }

        @Override
        public void insertContact(ContactEntity contactEntity) {
            entities.add(contactEntity);
        }

        @Override
        public void updateContact(ContactEntity contactEntity) {
            deleteContactById(contactEntity.id);
            entities.add(contactEntity);
        }

        @Override
        public void deleteContact(ContactEntity contactEntity) {
            deleteContactById(contactEntity.id);
        }

        @Override
        public void deleteContactById(UUID id) {
            entities.removeIf(entity -> entity.id.equals(id));
        }
    }
}
