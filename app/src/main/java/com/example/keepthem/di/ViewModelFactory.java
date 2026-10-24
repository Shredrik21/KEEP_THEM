package com.example.keepthem.di;

import com.example.keepthem.frontend.activity_statistics.StatisticsViewModel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.frontend.activity_contacts.ContactsViewModel;
import com.example.keepthem.frontend.activity_main.MainViewModel;

import java.util.function.LongSupplier;

/** Creates every ViewModel of the app with its dependencies from {@link AppContainer}. */
final class ViewModelFactory implements ViewModelProvider.Factory {
    private final ContactRepository contactRepository;
    private final LongSupplier clock;

    ViewModelFactory(ContactRepository contactRepository, LongSupplier clock) {
        this.contactRepository = contactRepository;
        this.clock = clock;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(MainViewModel.class)) {
            return (T) new MainViewModel(contactRepository.observeAll(), clock);
        }
        if (modelClass.isAssignableFrom(ContactsViewModel.class)) {
            return (T) new ContactsViewModel(contactRepository.observeAll(), clock);
        }
        if (modelClass.isAssignableFrom(StatisticsViewModel.class)) {
            return (T) new StatisticsViewModel(contactRepository.observeAll(), clock);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
