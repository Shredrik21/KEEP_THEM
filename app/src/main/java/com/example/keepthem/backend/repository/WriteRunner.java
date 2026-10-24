package com.example.keepthem.backend.repository;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

/** Runs a repository write on the IO executor and reports the outcome through {@code main}. */
public final class WriteRunner {
    private final ExecutorService io;
    private final Executor main;

    /**
     * @param main delivers callbacks; the app passes the main-thread executor, tests a direct one.
     */
    public WriteRunner(ExecutorService io, Executor main) {
        this.io = io;
        this.main = main;
    }

    public void run(Runnable work, ContactRepository.CallbackWrite callback) {
        io.execute(
                () -> {
                    try {
                        work.run();
                        main.execute(callback::onSuccess);
                    } catch (Exception e) {
                        main.execute(() -> callback.onError(e));
                    }
                });
    }
}
