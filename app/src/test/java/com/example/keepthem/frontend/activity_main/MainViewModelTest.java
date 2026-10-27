package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainViewModelTest {
    private static final long DAY = HomeState.DAY_MS;
    private static final long START = 100L * DAY;
    private static final long NOW = START + DAY / 2;

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private final List<HomeState> emitted = new ArrayList<>();
    private MutableLiveData<List<Contact>> contacts;
    private MutableLiveData<List<Interaction>> interactions;
    private MainViewModel viewModel;

    @Before
    public void setUp() {
        contacts = new MutableLiveData<>();
        interactions = new MutableLiveData<>();
        MutableLiveData<List<ContactChannel>> channels = new MutableLiveData<>();
        viewModel = new MainViewModel(contacts, interactions, channels, () -> NOW, now -> START);
        viewModel.getState().observeForever(emitted::add);
    }

    @Test
    public void nothingIsEmitted_untilContactsArrive() {
        interactions.setValue(List.of());

        assertTrue(emitted.isEmpty());
    }

    @Test
    public void state_isRecomputedWhenInteractionsChange() {
        UUID id = UUID.randomUUID();
        contacts.setValue(List.of(new Contact(id, "Kostya", 7, NOW - 20 * DAY)));
        assertEquals(1, last().open().size());

        contacts.setValue(List.of(new Contact(id, "Kostya", 7, NOW)));
        interactions.setValue(
                List.of(
                        Interaction.create(id, NOW - 20 * DAY, null, null),
                        Interaction.create(id, NOW, null, null)));

        assertTrue(last().open().isEmpty());
        assertEquals(1, last().done());
        assertEquals(1, last().goal());
    }

    @Test
    public void refresh_usesTheGivenTime() {
        contacts.setValue(List.of(Contact.create("Lena", 10, NOW)));
        assertTrue(last().open().isEmpty());

        viewModel.refresh(NOW + 9 * DAY);

        assertEquals(1, last().open().size());
    }

    @Test
    public void localMidnight_dropsTheTimeOfDay() {
        long midnight = MainViewModel.localMidnight(System.currentTimeMillis());

        assertEquals(midnight, MainViewModel.localMidnight(midnight + DAY / 3));
    }

    private HomeState last() {
        return emitted.get(emitted.size() - 1);
    }
}
