package com.example.keepthem.di;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.backend.channel.ContactChannelRepository;
import com.example.keepthem.backend.interaction.InteractionRepository;
import com.example.keepthem.backend.note.NoteRepository;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.frontend.activity_contacts.ContactsViewModel;
import com.example.keepthem.frontend.activity_main.MainViewModel;
import com.example.keepthem.frontend.activity_statistics.StatisticsViewModel;
import com.example.keepthem.usecase.home.DailyQuotaUseCase;

import java.util.function.LongSupplier;

/** Creates every ViewModel of the app with its dependencies from {@link AppContainer}. */
final class ViewModelFactory implements ViewModelProvider.Factory {
    private final ContactRepository contactRepository;
    private final InteractionRepository interactionRepository;
    private final ContactChannelRepository channelRepository;
    private final NoteRepository noteRepository;
    private final DailyQuotaUseCase dailyQuota;
    private final long startMarksSince;
    private final LongSupplier clock;

    ViewModelFactory(
            ContactRepository contactRepository,
            InteractionRepository interactionRepository,
            ContactChannelRepository channelRepository,
            NoteRepository noteRepository,
            DailyQuotaUseCase dailyQuota,
            long startMarksSince,
            LongSupplier clock) {
        this.contactRepository = contactRepository;
        this.interactionRepository = interactionRepository;
        this.channelRepository = channelRepository;
        this.noteRepository = noteRepository;
        this.dailyQuota = dailyQuota;
        this.startMarksSince = startMarksSince;
        this.clock = clock;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(MainViewModel.class)) {
            return (T)
                    new MainViewModel(
                            contactRepository.observeAll(),
                            interactionRepository.observeSince(0),
                            channelRepository.observeAll(),
                            noteRepository.observeWithReminder(),
                            dailyQuota,
                            clock);
        }
        if (modelClass.isAssignableFrom(ContactsViewModel.class)) {
            return (T)
                    new ContactsViewModel(
                            contactRepository.observeAll(),
                            interactionRepository.observeSince(0),
                            channelRepository.observeAll(),
                            clock);
        }
        if (modelClass.isAssignableFrom(StatisticsViewModel.class)) {
            // All talks, not only the 8 weeks of the chart: the channels card waits for the first
            // talk ever (Statistics.hasTalks).
            return (T)
                    new StatisticsViewModel(
                            contactRepository.observeAll(),
                            interactionRepository.observeSince(0),
                            startMarksSince,
                            clock);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
