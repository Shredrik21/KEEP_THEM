# usecase — scenarios over repositories (business operations)

**Packages:** `app/src/main/java/com/example/keepthem/usecase/` (only `contact/` so far)
**Purpose:** operations called by UI/ViewModel: input validation and writing through the repository (ADR-10).
**Files:** `contact/CreateContactUseCase` (form validation + `createContact`, which also writes the first interaction; time from `LongSupplier clock`), `contact/ContactInputValidator` (input validation by `ContactRules`, plain Java; moved from `actions/contact`).
**Public API:** `CreateContactUseCase.execute(name, thresholdDays, Listener)` — `onCreated()` or `onFailed(String)`; `ContactInputValidator.validate(name, thresholdDays)` — error text or `null`.
**Depends on:** repository, contact/domain; `android.util.Log`.
**Used by:** `AddContactFragment` (via `AppContainer.createContactUseCase()`).
**Invariants:** invalid input never reaches the repository; a new contact's `lastInteraction` = `clock` at call time; write error → `SAVE_ERROR`, details in `Log.e`.
**Tests:** `usecase/contact/CreateContactUseCaseTest` (3): save with fixed time, validation error without write, repository error; `ContactInputValidatorTest` (11). `./gradlew :app:testDebugUnitTest`.
**Problems:** messages mix EN/RU and are not in `strings.xml`; `AddContactFragment` calls the use case directly, without a form ViewModel.
**Plans:** phase 4 — add-form ViewModel; phase 5 — `LogInteractionUseCase` and other scenarios.
**Verified against code:** 2026-10-24, phase 3
