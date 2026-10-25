# usecase — scenarios over repositories (business operations)

**Packages:** `app/src/main/java/com/example/keepthem/usecase/` (`contact/`, `interaction/`, `note/`)
**Purpose:** operations called by UI/ViewModel: input validation and writing through the repository (ADR-10).
**Files:** `contact/CreateContactUseCase` (form validation + `createContact`, then channels and notes from the form through `ExtrasWriter`), `contact/UpdateContactUseCase` (edit name/limit keeping id and `lastInteraction`; delete), `contact/ContactInputValidator`, `interaction/LogInteractionUseCase` ("I contacted them": interaction at `clock`, comment trimmed and cut to 500, blank → null; writes through `Recorder`), `note/SaveNoteUseCase` (create/edit/delete, title 1–200 chars; writes through `Store`).
**Public API:** `CreateContactUseCase.execute(name, days, Listener)` and `execute(name, days, Map<ChannelType,String> handles, List<String> noteTitles, Listener)`; `UpdateContactUseCase.update(contact, name, days, Listener)`, `delete(contact, Listener)`; `LogInteractionUseCase.execute(contactId, channel, comment, Listener)`; `SaveNoteUseCase.create/edit/delete`; `ContactInputValidator.validate(name, days)`.
**Depends on:** repository, contact/domain, interaction/domain, note/domain, channel/domain; `android.util.Log`. Writers are small interfaces (`Recorder`, `Store`, `ExtrasWriter`) that `AppContainer` binds to the repositories, so tests need no Room.
**Used by:** `AddContactFragment`, `ContactDetailFragment` (via `AppContainer`).
**Invariants:** invalid input never reaches the repository; a new contact's `lastInteraction` = `clock` at call time; write error → `SAVE_ERROR`, details in `Log.e`.
**Tests:** `CreateContactUseCaseTest` (3), `CreateContactExtrasTest` (3), `UpdateContactUseCaseTest` (3), `ContactInputValidatorTest` (11), `LogInteractionUseCaseTest` (4), `SaveNoteUseCaseTest` (4). `./gradlew :app:testDebugUnitTest`.
**Problems:** messages are Russian Java constants (use cases have no `Context`), not `strings.xml` (ADR-21); contact and its extras are two transactions (extras error → `EXTRAS_ERROR`, contact stays).
**Plans:** phase 6 — reminder scheduling on note save; phase 7 — channel in `LogInteractionUseCase` from intents.
**Verified against code:** 2026-10-25, iteration B (`LogInteractionUseCase.execute` returns the interaction; `undo(interaction, listener)` with `Remover`, `UNDO_ERROR`; tests +2)
