package com.example.keepthem.frontend.activity_statistics;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.List;
import java.util.function.LongSupplier;

/**
 * Statistics page state, recomputed on every change of the contacts or interactions table. Nothing
 * is emitted until the contacts have arrived, so "no data" never flashes while Room is loading.
 */
public class StatisticsViewModel extends ViewModel {
    private final MediatorLiveData<Statistics> statistics = new MediatorLiveData<>();

    /** {@code startMarksSince}: see {@link Statistics#of(List, List, long, long)}. */
    public StatisticsViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            long startMarksSince,
            LongSupplier clock) {
        Runnable recompute =
                () -> {
                    if (contacts.getValue() == null) return;
                    statistics.setValue(
                            Statistics.of(
                                    contacts.getValue(),
                                    interactions.getValue(),
                                    clock.getAsLong(),
                                    startMarksSince));
                };
        statistics.addSource(contacts, list -> recompute.run());
        statistics.addSource(interactions, list -> recompute.run());
    }

    public LiveData<Statistics> getStatistics() {
        return statistics;
    }
}
