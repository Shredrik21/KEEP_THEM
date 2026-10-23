package com.example.keepthem.frontend.activity_main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.contact.domain.Contact;

import java.util.List;
import java.util.function.LongSupplier;

/** Main screen state: contact counts per status, recomputed whenever the contacts change. */
public class MainViewModel extends ViewModel {
    private final LiveData<StatusCounts> statusCounts;

    public MainViewModel(LiveData<List<Contact>> contacts, LongSupplier clock) {
        statusCounts = Transformations.map(contacts,
                list -> StatusCounts.of(list, clock.getAsLong()));
    }

    public LiveData<StatusCounts> getStatusCounts() {
        return statusCounts;
    }
}
