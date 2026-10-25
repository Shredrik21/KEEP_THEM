package com.example.keepthem.usecase.interaction;

import android.util.Log;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.UUID;
import java.util.function.LongSupplier;

/**
 * "I contacted them": writes an interaction at the current time; the repository moves the contact's
 * {@code lastInteraction} forward in the same transaction, so the status warms up.
 */
public class LogInteractionUseCase {

    /** Saves the interaction; {@code InteractionRepository::recordInteraction} in the app. */
    public interface Recorder {
        void record(Interaction interaction, ContactRepository.CallbackWrite callback);
    }

    /** Deletes an interaction; {@code InteractionRepository::removeInteraction} in the app. */
    public interface Remover {
        void remove(
                Interaction interaction,
                long previousLastInteraction,
                ContactRepository.CallbackWrite callback);
    }

    public interface Listener {
        void onLogged();

        void onFailed(String error);
    }

    public static final String SAVE_ERROR = "Не удалось сохранить связь";
    public static final String UNDO_ERROR = "Не удалось отменить отметку";
    public static final int COMMENT_MAX_LENGTH = 500;
    private static final String LOG_TAG = LogInteractionUseCase.class.getSimpleName();

    private final Recorder recorder;
    private final Remover remover;
    private final LongSupplier clock;

    public LogInteractionUseCase(Recorder recorder, LongSupplier clock) {
        this(recorder, null, clock);
    }

    public LogInteractionUseCase(Recorder recorder, Remover remover, LongSupplier clock) {
        this.recorder = recorder;
        this.remover = remover;
        this.clock = clock;
    }

    /**
     * {@code channel} may be null; a blank comment is stored as null, a long one is cut. Returns
     * the interaction being saved, so the caller can offer {@link #undo}.
     */
    public Interaction execute(UUID contactId, ChannelType channel, String comment, Listener listener) {
        Interaction interaction =
                Interaction.create(contactId, clock.getAsLong(), channel, normalize(comment));
        recorder.record(
                interaction,
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        listener.onLogged();
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(LOG_TAG, "Не удалось сохранить связь с " + contactId, e);
                        listener.onFailed(SAVE_ERROR);
                    }
                });
        return interaction;
    }

    /**
     * Removes an interaction logged by {@link #execute} and restores the contact's previous last
     * interaction, so its status goes back.
     */
    public void undo(Interaction interaction, long previousLastInteraction, Listener listener) {
        if (remover == null) {
            listener.onFailed(UNDO_ERROR);
            return;
        }
        remover.remove(
                interaction,
                previousLastInteraction,
                new ContactRepository.CallbackWrite() {
                    @Override
                    public void onSuccess() {
                        listener.onLogged();
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.e(LOG_TAG, "Не удалось отменить отметку " + interaction.getId(), e);
                        listener.onFailed(UNDO_ERROR);
                    }
                });
    }

    static String normalize(String comment) {
        if (comment == null || comment.isBlank()) return null;
        String trimmed = comment.trim();
        return trimmed.length() > COMMENT_MAX_LENGTH
                ? trimmed.substring(0, COMMENT_MAX_LENGTH)
                : trimmed;
    }
}
