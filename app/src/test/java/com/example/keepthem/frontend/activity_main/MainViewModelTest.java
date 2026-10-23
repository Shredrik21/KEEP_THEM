package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.backend.contact.domain.Contact;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class MainViewModelTest {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final long NOW = 100L * DAY_MS;

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private final List<StatusCounts> emitted = new ArrayList<>();
    private MutableLiveData<List<Contact>> contacts;

    @Before
    public void setUp() {
        contacts = new MutableLiveData<>();
        MainViewModel viewModel = new MainViewModel(contacts, () -> NOW);
        viewModel.getStatusCounts().observeForever(emitted::add);
    }

    @Test
    public void statusCounts_countsContactsPerStatusAtFixedNow() {
        contacts.setValue(List.of(
                contactDaysAgo("Hot", 10, 0),
                contactDaysAgo("Hot2", 10, 1),
                contactDaysAgo("Warm", 10, 5),
                contactDaysAgo("Chilly", 10, 8),
                contactDaysAgo("Cold", 10, 12)));

        StatusCounts counts = last();
        assertEquals(2, counts.get(ConnectionStatus.HOT));
        assertEquals(1, counts.get(ConnectionStatus.WARM));
        assertEquals(1, counts.get(ConnectionStatus.CHILLY));
        assertEquals(1, counts.get(ConnectionStatus.COLD));
    }

    @Test
    public void statusCounts_isZeroForEveryStatusWhenThereAreNoContacts() {
        contacts.setValue(new ArrayList<>());

        StatusCounts counts = last();
        for (ConnectionStatus status : ConnectionStatus.values()) {
            assertEquals(0, counts.get(status));
        }
    }

    @Test
    public void statusCounts_treatsNullListAsEmpty() {
        contacts.setValue(null);

        assertEquals(0, last().get(ConnectionStatus.HOT));
    }

    @Test
    public void statusCounts_isRecomputedWhenContactsChange() {
        contacts.setValue(List.of(contactDaysAgo("Anna", 10, 0)));
        contacts.setValue(List.of(contactDaysAgo("Anna", 10, 0), contactDaysAgo("Boris", 10, 20)));

        assertEquals(2, emitted.size());
        assertEquals(1, last().get(ConnectionStatus.HOT));
        assertEquals(1, last().get(ConnectionStatus.COLD));
    }

    private StatusCounts last() {
        return emitted.get(emitted.size() - 1);
    }

    private static Contact contactDaysAgo(String name, int thresholdDays, int daysAgo) {
        return Contact.create(name, thresholdDays, NOW - daysAgo * DAY_MS);
    }
}
