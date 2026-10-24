# Architecture

> Answers "who calls whom". "Now" describes the code as it is, "Target" is where we are going. After each architectural phase (2, 3, 4, 8) move what is done from "Target" to "Now".

## Now (2026-10-24)

- One `MainActivity` with a `NavHostFragment` (ADR-7, ADR-16). Start destination `PagerFragment` (`ViewPager2`: Home → Contacts → Statistics → Settings, swipes, no bottom navigation). AddContact and the contact screen (`contactDetail`, argument `contactId` in a `Bundle`) are `nav_graph.xml` destinations on top of the pager. Back: Navigation pops AddContact; not on Home → Home; on Home → exit.
- Main screen and contact list are MVVM: the fragment observes ViewModel `LiveData` (`MainViewModel`, `ContactsViewModel`); the ViewModel gets `LiveData<List<Contact>>` from `ContactRepository.observeAll()` and a `LongSupplier` clock.
- The add form calls `CreateContactUseCase` (package `usecase`); menu buttons call `PagerFragment.showPage` or `NavController.navigate`.
- `ContactRepository`: reads via Room `LiveData`, writes on a single-thread executor with callbacks via the main executor.
- Room v3 (phase 3): `contacts`, `interactions`, `notes`, `contact_channels`; repositories `InteractionRepository`, `NoteRepository`, `ContactChannelRepository` share one `WriteRunner` (write on `io`, callback on main). They have no callers until phase 5.
- Reminders (phase 6, ADR-18): `KEEP_THEM_APP` creates the notification channel and enqueues the periodic `CoolingCheckWorker`; note writes through `AppContainer.saveNoteUseCase()` schedule or cancel `NoteReminderWorker`; notifications open `contactDetail` through `NavDeepLinkBuilder`.
- Manual DI: `KEEP_THEM_APP` creates `AppContainer` (package `di`), which creates the DB, executor, repository, use cases and `ViewModelFactory`; screens get it via `AppContainer.from(context)`. No static fields.
- UI is painted in Java in a few places (status colours, text gradients, manual `setVisibility`): full list in `docs/design/ui-audit.md`.

### Module graph

Duplicates the "Depends on" column of `MODULES.md`; redrawn only in architectural phases (2, 3, 4, 8).

```
KEEP_THEM_APP ─► di (AppContainer, ViewModelFactory) ─► database ─► contact/data, interaction, note, channel
                  ├─► repository (ContactRepository, WriteRunner) ─► contact/data, contact/domain
                  ├─► interaction, note, channel repositories ─► WriteRunner
                  ├─► usecase ─► repository, contact/domain
                  └─► MainViewModel, ContactsViewModel ─► contact/domain
MainActivity ─► nav_graph: PagerFragment ─► HomeFragment (MainViewModel) ─► di, helpers
     ├─► activity_add_contact (graph destination) ─► di, usecase
     ├─► contact_detail (graph destination, ContactDetailViewModel) ─► di, usecase, helpers
     ├─► activity_contacts (ContactsViewModel, ListAdapter) ─► di, helpers ─► contact/domain
     └─► activity_settings, activity_statistics
frontend/notes — commented out; backend/note wired in di only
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
Room v3 (DAO · Entity · Mapper · Migration) — done in phase 3

AppContainer (in Application) creates and hands out: db, executor, repos, use cases, VM Factory
ReminderWorker (WorkManager) → notification
:telegram → MessengerActivitySource → LogInteractionUseCase
```

Navigation (ADR-7, ADR-16): one `MainActivity` with `NavHostFragment`; start destination `PagerFragment` (`ViewPager2`: Home → Contacts → Statistics → Settings, swipes, no bottom navigation); AddContact, ContactDetail and later screens are `nav_graph.xml` destinations on top of the pages; deep links declared in the graph.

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
