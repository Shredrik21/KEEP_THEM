package com.example.keepthem.frontend.activity_statistics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class StatisticsViewModelTest {
    private static final long NOW = 1_000L * 24 * 60 * 60 * 1000;

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private final List<Statistics> emitted = new ArrayList<>();
    private MutableLiveData<List<Contact>> contacts;
    private MutableLiveData<List<Interaction>> interactions;

    @Before
    public void setUp() {
        contacts = new MutableLiveData<>();
        interactions = new MutableLiveData<>();
        new StatisticsViewModel(contacts, interactions, 0, () -> NOW)
                .getStatistics()
                .observeForever(emitted::add);
    }

    @Test
    public void interactionsBeforeContacts_emitNothing() {
        interactions.setValue(List.of());

        assertTrue(emitted.isEmpty());
    }

    @Test
    public void contacts_emitTheStatistics() {
        contacts.setValue(List.of(Contact.create("Lena", 10, NOW)));

        assertEquals(1, emitted.size());
        assertEquals(1, emitted.get(0).total);
    }
}
