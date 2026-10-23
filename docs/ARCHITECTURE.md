# Architecture

> Answers "who calls whom". "Now" describes the code as it is, "Target" is where we are going. After each architectural phase (2, 3, 4, 8) move what is done from "Target" to "Now".

## Now (2026-10-23)

- Several Activities; fragments are shown and hidden by hand by id.
- Main screen and contact list are MVVM: the Activity observes ViewModel `LiveData` (`MainViewModel`, `ContactsViewModel`); the ViewModel gets `LiveData<List<Contact>>` from `ContactRepository.observeAll()` and a `LongSupplier` clock.
- The add form calls `CreateContactUseCase` (package `usecase`); navigation buttons are `Action` classes via `ActionBinder` (until phase 4).
- `ContactRepository`: reads via Room `LiveData`, writes on a single-thread executor with callbacks via the main executor.
- Manual DI: `KEEP_THEM_APP` creates `AppContainer` (package `di`), which creates the DB, executor, repository, use cases and `ViewModelFactory`; screens get it via `AppContainer.from(context)`. No static fields.
- UI is painted in Java in a few places (status colours, text gradients, manual `setVisibility`): full list in `docs/design/ui-audit.md`.

### Module graph

Duplicates the "Depends on" column of `MODULES.md`; redrawn only in architectural phases (2, 3, 4, 8).

```
KEEP_THEM_APP ─► di (AppContainer, ViewModelFactory) ─► database ─► contact/data ─► contact/domain
                  ├─► repository ─► contact/data, contact/domain
                  ├─► usecase ─► repository, contact/domain
                  └─► MainViewModel, ContactsViewModel ─► contact/domain
activity_main (MainViewModel) ─► di, actions, helpers
     ├─► activity_add_contact ─► di, usecase, actions
     ├─► activity_contacts (ContactsViewModel, ListAdapter) ─► di, helpers ─► contact/domain
     └─► activity_settings, activity_statistics
notes (entities + frontend/notes) — not wired to anything
```

## Target

```
UI (Fragments + Adapters, rendering only)
   │ observe
ViewModels → LiveData<UiState>
   │ call
Use cases (CreateContact, LogInteraction, …)
   │
Domain models (Contact, Interaction, Note, ConnectionStatus) — immutable
   │
Repositories (read: LiveData from DAO, write: executor)
   │
Room v3 (DAO · Entity · Mapper · Migration)

AppContainer (in Application) creates and hands out: db, executor, repos, use cases, VM Factory
ReminderWorker (WorkManager) → notification
:telegram → MessengerActivitySource → LogInteractionUseCase
```

Navigation (ADR-7): one `MainActivity`, screens are fragments, main screens switch by swipe, no bottom navigation. Whether Navigation component handles AddContact / ContactDetail / deep links is decided in phase 4.

## Layer dependency rules

| Layer | May depend on | Must not depend on |
|---|---|---|
| UI | ViewModel, domain | repository, data, Room |
| ViewModel | use cases, domain | Android View, data |
| Use case | repository, domain | UI, ViewModel |
| Domain | nothing (plain Java) | Android, Room |
| Repository / data | domain, Room | UI, ViewModel |

## Conventions

- A ViewModel gets its dependencies through the constructor (`LiveData` from the repository, `LongSupplier` clock) and is created by `ViewModelFactory` from `AppContainer` (ADR-11).
- Domain models are immutable: final fields, validation in the constructor, static `create(...)`, immutable lists.
- Validation errors go through `Listener.onFailed(String)`; logging via `Log.w/e` with the class `TAG`.
- Time (`now`) is passed in from outside so status calculation is testable.
- Tests: JUnit4 in `app/src/test/java/com/example/keepthem/`, on device — `androidTest`.

## Commands

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest   # phone via adb
./gradlew :app:lintDebug
```
