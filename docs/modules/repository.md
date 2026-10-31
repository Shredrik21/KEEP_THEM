# backend/repository — contact access: reads via LiveData, writes on executor

**Packages:** `app/src/main/java/com/example/keepthem/backend/repository/`
**Purpose:** single access point for contacts: observing the list via `LiveData`, one-off reads and writes on a single-thread IO executor with callbacks.
**Files:** `ContactRepository` (`CallbackRead<R>`, `CallbackWrite`), `WriteRunner` (runs a write on `io`, reports through `main`; shared by interaction, note and channel repositories).
**Public API:** `observeAll()` — `LiveData<List<Contact>>`, Room re-emits on any table change; `getAllContacts`, `getContactById` — one-off reads; `createContact` (contact + first interaction `Interaction.start` in one transaction), `updateContact`, `deleteContact`, `deleteContactById` — writes.
**Depends on:** contact/data, contact/domain; androidx.lifecycle (`Transformations.map`).
**Used by:** `AppContainer` (creates), `ViewModelFactory` (`observeAll` for `MainViewModel`, `ContactsViewModel`), `CreateContactUseCase` (`createContact`).
**Invariants:** DAO is called on `io`, all callbacks go through `Executor main` (`Context.getMainExecutor()` in the app, direct in tests); `observeAll` mapping runs on the main thread; null from DAO → empty list.
**Tests:** `ContactRepositoryTest` (8): read callbacks via main, empty list, null for unknown id, one IO task in `deleteContact`, `observeAll` maps entities and null → empty list. `createContact` writes the first interaction, marked `START_COMMENT`. Fakes: `testutil/FakeContactDao`, `testutil/DirectExecutorService`.
**Problems:** `observeAll` mapping on the main thread (move to `io` for large lists); `getAllContacts`, `getContactById`, `update`, `delete` have no callers yet.
**Plans:** phase 5 — contact screen (`getContactById`, `update`).
**Verified against code:** 2026-10-31 (first interaction is `Interaction.start`); 2026-10-24, phase 3
