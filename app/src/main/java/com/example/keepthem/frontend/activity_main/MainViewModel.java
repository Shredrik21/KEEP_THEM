package com.example.keepthem.frontend.activity_main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.Calendar;
import java.util.List;
import java.util.function.LongSupplier;
import java.util.function.LongUnaryOperator;

/**
 * Home state (redesign W): open rings, today's talks and the day goal, recomputed whenever
 * contacts, interactions or channels change, and on {@link #refresh} (e.g. after midnight).
 */
public class MainViewModel extends ViewModel {
    private final MediatorLiveData<HomeState> state = new MediatorLiveData<>();
    private final LongUnaryOperator startOfDay;
    private List<Contact> lastContacts;
    private List<Interaction> lastInteractions;
    private List<ContactChannel> lastChannels;

    public MainViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            LiveData<List<ContactChannel>> channels,
            LongSupplier clock) {
        this(contacts, interactions, channels, clock, MainViewModel::localMidnight);
    }

    MainViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            LiveData<List<ContactChannel>> channels,
            LongSupplier clock,
            LongUnaryOperator startOfDay) {
        this.startOfDay = startOfDay;
        state.addSource(
                contacts,
                list -> {
                    lastContacts = list;
                    publish(clock.getAsLong());
                });
        state.addSource(
                interactions,
                list -> {
                    lastInteractions = list;
                    if (lastContacts != null) publish(clock.getAsLong());
                });
        state.addSource(
                channels,
                list -> {
                    lastChannels = list;
                    if (lastContacts != null) publish(clock.getAsLong());
                });
    }

    public LiveData<HomeState> getState() {
        return state;
    }

    /** Recomputes with the current time, e.g. when the app comes back after midnight. */
    public void refresh(long now) {
        if (lastContacts != null) publish(now);
    }

    private void publish(long now) {
        state.setValue(
                HomeState.of(
                        lastContacts,
                        lastInteractions,
                        lastChannels,
                        now,
                        startOfDay.applyAsLong(now)));
    }

    /** Local midnight of {@code now} in the device time zone. */
    static long localMidnight(long now) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(now);
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day.getTimeInMillis();
    }
}
