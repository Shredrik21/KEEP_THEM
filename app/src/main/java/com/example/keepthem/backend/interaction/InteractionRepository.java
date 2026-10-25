package com.example.keepthem.backend.interaction;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.keepthem.backend.interaction.data.InteractionDao;
import com.example.keepthem.backend.interaction.data.InteractionMapper;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.backend.repository.WriteRunner;

import java.util.List;
import java.util.UUID;

/** Interaction history of a contact, newest first. Also feeds the statistics page. */
public class InteractionRepository {
    private final InteractionDao interactionDao;
    private final WriteRunner writer;

    public InteractionRepository(InteractionDao interactionDao, WriteRunner writer) {
        this.interactionDao = interactionDao;
        this.writer = writer;
    }

    public LiveData<List<Interaction>> observeForContact(UUID contactId) {
        return Transformations.map(
                interactionDao.observeForContact(contactId), InteractionMapper::toDomain);
    }

    /** All interactions of every contact at or after {@code since}, for statistics. */
    public LiveData<List<Interaction>> observeSince(long since) {
        return Transformations.map(interactionDao.observeSince(since), InteractionMapper::toDomain);
    }

    /**
     * Saves the interaction and moves the contact's last interaction forward in one transaction.
     */
    public void recordInteraction(
            Interaction interaction, ContactRepository.CallbackWrite callback) {
        writer.run(
                () -> interactionDao.recordInteraction(InteractionMapper.toEntity(interaction)),
                callback);
    }

    /** Deletes a just-logged interaction ("Отменить") and restores the contact's last one. */
    public void removeInteraction(
            Interaction interaction,
            long previousLastInteraction,
            ContactRepository.CallbackWrite callback) {
        writer.run(
                () ->
                        interactionDao.undoInteraction(
                                interaction.getId(),
                                interaction.getContactId(),
                                previousLastInteraction),
                callback);
    }
}
