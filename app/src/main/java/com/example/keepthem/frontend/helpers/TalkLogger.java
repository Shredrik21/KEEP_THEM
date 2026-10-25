package com.example.keepthem.frontend.helpers;

import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.interaction.domain.Interaction;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.usecase.interaction.LogInteractionUseCase;

import java.util.UUID;

/**
 * "We talked" from any screen: logs the interaction and shows a Snackbar with "Отменить", which
 * deletes it again so the contact's status goes back.
 */
public final class TalkLogger {

    /** Called after the interaction is saved, e.g. to clear a comment field. */
    public interface OnLogged {
        void run();
    }

    private TalkLogger() {}

    public static void log(
            Fragment fragment,
            @Nullable View anchor,
            UUID contactId,
            long previousLastInteraction,
            String name,
            @Nullable ChannelType channel,
            @Nullable String comment,
            @Nullable OnLogged onLogged,
            @Nullable Runnable onFailed) {
        LogInteractionUseCase useCase =
                AppContainer.from(fragment.requireContext()).logInteractionUseCase();
        Interaction[] saved = new Interaction[1];
        saved[0] =
                useCase.execute(
                        contactId,
                        channel,
                        comment,
                        new LogInteractionUseCase.Listener() {
                            @Override
                            public void onLogged() {
                                View root = fragment.getView();
                                if (root == null) return;
                                if (onLogged != null) onLogged.run();
                                Feedback.showUndo(
                                        root,
                                        fragment.getString(R.string.feedback_talked, name),
                                        anchor,
                                        () ->
                                                undo(
                                                        fragment,
                                                        useCase,
                                                        saved[0],
                                                        previousLastInteraction));
                            }

                            @Override
                            public void onFailed(String error) {
                                if (onFailed != null) onFailed.run();
                                View root = fragment.getView();
                                if (root != null) Feedback.error(root, error);
                            }
                        });
    }

    private static void undo(
            Fragment fragment,
            LogInteractionUseCase useCase,
            Interaction interaction,
            long previousLastInteraction) {
        useCase.undo(
                interaction,
                previousLastInteraction,
                new LogInteractionUseCase.Listener() {
                    @Override
                    public void onLogged() {
                        View root = fragment.getView();
                        if (root != null) {
                            Feedback.show(root, fragment.getString(R.string.feedback_undone));
                        }
                    }

                    @Override
                    public void onFailed(String error) {
                        View root = fragment.getView();
                        if (root != null) Feedback.error(root, error);
                    }
                });
    }
}
