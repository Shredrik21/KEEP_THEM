# di — manual DI: creates and hands out app dependencies

**Packages:** `app/src/main/java/com/example/keepthem/di/`
**Purpose:** composition root (ADR-2): creates the DB, IO executor, `ContactRepository`, `InteractionRepository`, `NoteRepository`, `ContactChannelRepository` (sharing one `WriteRunner`), use cases and the ViewModel factory once; screens get them via `AppContainer.from(context)`.
**Files:** `AppContainer` (creates and holds dependencies, lives in `KEEP_THEM_APP`), `ViewModelFactory` (package-private, creates `MainViewModel`, `ContactsViewModel`, `StatisticsViewModel` over all interactions, `observeSince(0)`, with `AppSettings.startMarksSince` read once when the container is built).
**Public API:** `AppContainer.from(Context)`; repository getters; `createContactUseCase()` (with `writeContactExtras`: channels + notes in one Room transaction), `logInteractionUseCase()`, `updateContactUseCase()`, `saveNoteUseCase()`; `getViewModelFactory()`; `contactDetailViewModelFactory(UUID)` — factory bound to one contact.
**Depends on:** app (`KEEP_THEM_APP`), database, repository, interaction, note, channel, usecase, screen-main, screen-contacts (ViewModel classes); androidx.lifecycle.
**Used by:** `KEEP_THEM_APP.onCreate`, `HomeFragment`, `ContactsFragment`, `AddContactFragment`, `ContactDetailFragment`.
**Invariants:** one `ContactRepository` and one single-thread IO executor per process; repository callbacks go through `Context.getMainExecutor()`; clock is `System::currentTimeMillis`, replaced in ViewModel and use case tests.
**Tests:** none (wiring only; behaviour covered by ViewModel and use case tests).
**Problems:** `ViewModelFactory.create` is an `if` chain by class that grows with every screen; the IO executor is never shut down (lives for the whole process).
**Plans:** revisit Hilt at > 15 dependencies (ADR-2).
**Verified against code:** 2026-10-31 (`StatisticsViewModel` gets all interactions and `startMarksSince`); 2026-10-24, phase 9
