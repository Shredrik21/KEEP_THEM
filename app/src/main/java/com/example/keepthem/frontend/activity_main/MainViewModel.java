package com.example.keepthem.frontend.activity_main;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.note.domain.Note;
import com.example.keepthem.usecase.home.DailyQuotaUseCase;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.function.LongUnaryOperator;

/**
 * Home state (redesign W): today's quota (ADR-22), today's talks and the day goal, recomputed
 * whenever contacts, interactions or channels change, and on {@link #refresh} (e.g. after midnight,
 * when a new quota is picked).
 */
public class MainViewModel extends ViewModel {
    private final MediatorLiveData<HomeState> state = new MediatorLiveData<>();
    private final LongUnaryOperator startOfDay;
    private final DailyQuotaUseCase quota;
    private List<Contact> lastContacts;
    private List<Interaction> lastInteractions;
    private List<ContactChannel> lastChannels;
    private LiveData<List<Note>> reminders = new MutableLiveData<>(List.of());

    public MainViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            LiveData<List<ContactChannel>> channels,
            DailyQuotaUseCase quota,
            LongSupplier clock) {
        this(contacts, interactions, channels, quota, clock, MainViewModel::localMidnight);
    }

    /** With the notes that have a reminder, for the reminder line and the bell marks. */
    public MainViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            LiveData<List<ContactChannel>> channels,
            LiveData<List<Note>> reminders,
            DailyQuotaUseCase quota,
            LongSupplier clock) {
        this(contacts, interactions, channels, quota, clock);
        this.reminders = reminders;
    }

    /**
     * Notes with a reminder, for the reminder line of Home's card and the bell marks on Home and
     * Contacts ({@link com.example.keepthem.frontend.helpers.ReminderPick}).
     */
    public LiveData<List<Note>> getReminders() {
        return reminders;
    }

    /** The one channel the card shows for three or more: most used with this person, else first. */
    @Nullable
    public ContactChannel favouriteChannel(UUID contactId, List<ContactChannel> channels) {
        return FavouriteChannel.pick(channels, lastInteractions, contactId);
    }

    MainViewModel(
            LiveData<List<Contact>> contacts,
            LiveData<List<Interaction>> interactions,
            LiveData<List<ContactChannel>> channels,
            DailyQuotaUseCase quota,
            LongSupplier clock,
            LongUnaryOperator startOfDay) {
        this.startOfDay = startOfDay;
        this.quota = quota;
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
        long midnight = startOfDay.applyAsLong(now);
        List<UUID> today = quota.quotaFor(lastContacts, lastInteractions, now, midnight);
        state.setValue(
                HomeState.of(lastContacts, lastInteractions, lastChannels, today, now, midnight));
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
