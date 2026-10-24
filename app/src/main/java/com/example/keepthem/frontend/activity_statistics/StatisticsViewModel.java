package com.example.keepthem.frontend.activity_statistics;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.contact.domain.Contact;

import java.util.List;
import java.util.function.LongSupplier;

/** Statistics page state, recomputed on every change of the contacts table. */
public class StatisticsViewModel extends ViewModel {
    private final LiveData<Statistics> statistics;

    public StatisticsViewModel(LiveData<List<Contact>> contacts, LongSupplier clock) {
        statistics = Transformations.map(contacts, list -> Statistics.of(list, clock.getAsLong()));
    }

    public LiveData<Statistics> getStatistics() {
        return statistics;
    }
}
