package com.example.keepthem.usecase.interaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.Test;

public class LogInteractionUseCaseTest {
    private static final long NOW = 1_700_000_000_000L;
    private final UUID contactId = UUID.randomUUID();
    private final List<Interaction> recorded = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private int logged;

    private final LogInteractionUseCase.Listener listener = new LogInteractionUseCase.Listener() {
        @Override
        public void onLogged() {
            logged++;
        }

        @Override
        public void onFailed(String error) {
            errors.add(error);
        }
    };

    @Test
    public void execute_recordsInteractionAtCurrentTimeWithChannelAndComment() {
        new LogInteractionUseCase((i, cb) -> { recorded.add(i); cb.onSuccess(); }, () -> NOW)
                .execute(contactId, ChannelType.TELEGRAM, "  поговорили  ", listener);

        assertEquals(1, logged);
        Interaction saved = recorded.get(0);
        assertEquals(contactId, saved.getContactId());
        assertEquals(NOW, saved.getTimestamp());
        assertEquals(ChannelType.TELEGRAM, saved.getChannel());
        assertEquals("поговорили", saved.getComment());
    }

    @Test
    public void execute_storesBlankCommentAsNull() {
        new LogInteractionUseCase((i, cb) -> { recorded.add(i); cb.onSuccess(); }, () -> NOW)
                .execute(contactId, null, "   ", listener);

        assertNull(recorded.get(0).getComment());
        assertNull(recorded.get(0).getChannel());
    }

    @Test
    public void execute_reportsSaveError() {
        new LogInteractionUseCase((i, cb) -> cb.onError(new IllegalStateException("io")), () -> NOW)
                .execute(contactId, null, null, listener);

        assertEquals(List.of(LogInteractionUseCase.SAVE_ERROR), errors);
        assertEquals(0, logged);
    }

    @Test
    public void normalize_cutsLongComment() {
        String longComment = "a".repeat(LogInteractionUseCase.COMMENT_MAX_LENGTH + 10);
        assertEquals(LogInteractionUseCase.COMMENT_MAX_LENGTH,
                LogInteractionUseCase.normalize(longComment).length());
    }

    @Test
    public void undo_removesTheLoggedInteractionAndPassesPreviousLast() {
        List<Interaction> removed = new ArrayList<>();
        List<Long> restored = new ArrayList<>();
        LogInteractionUseCase useCase =
                new LogInteractionUseCase(
                        (i, cb) -> cb.onSuccess(),
                        (i, previous, cb) -> {
                            removed.add(i);
                            restored.add(previous);
                            cb.onSuccess();
                        },
                        () -> NOW);

        Interaction saved = useCase.execute(contactId, null, null, listener);
        useCase.undo(saved, NOW - 5_000L, listener);

        assertEquals(List.of(saved), removed);
        assertEquals(List.of(NOW - 5_000L), restored);
        assertEquals(2, logged);
    }

    @Test
    public void undo_withoutRemoverReportsError() {
        LogInteractionUseCase useCase =
                new LogInteractionUseCase((i, cb) -> cb.onSuccess(), () -> NOW);

        useCase.undo(useCase.execute(contactId, null, null, listener), NOW, listener);

        assertEquals(List.of(LogInteractionUseCase.UNDO_ERROR), errors);
    }
}
