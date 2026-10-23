# Phase 2 — MVVM and DI foundation

**Status:** ✅ · **Size:** M · **Command:** `/orch-refine-code` · **Started:** 2026-10-23 · **Closed:** 2026-10-23

## Goal
The main screen and the contact list work on real data.

## Before start
Phase 1 closed (tests protect the refactoring).

## Scope
- [x] `AppContainer` instead of static fields in `KEEP_THEM_APP`
- [x] `ContactDao.observeAll(): LiveData`, `repository.observeAll()`
- [x] `MainViewModel`: counters by `ConnectionStatus` instead of 15/16/13/1
- [x] `ContactsViewModel` + `ContactAdapter` on ListAdapter/DiffUtil

## Out of scope
- Navigation (phase 4), add-form ViewModel (phase 4), row accent instead of fill (backlog)

## Affected files and modules
| Module | What changes |
|---|---|
| [app](../modules/app.md) | statics → `AppContainer` (new module `di`) |
| [contact-data](../modules/contact-data.md) | `ContactDao.observeAll()` |
| [repository](../modules/repository.md) | `observeAll()` via `LiveData` |
| [screen-main](../modules/screen-main.md) | `MainViewModel`, counters from DB |
| [screen-contacts](../modules/screen-contacts.md) | `ContactsViewModel`, `ContactAdapter` on `ListAdapter` |
| [actions](../modules/actions.md) | partly replaced by use cases (clarify at the start of the phase) |

## Tests
ViewModel tests with `InstantTaskExecutorRule`, fixed `now`

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] UI decisions recorded in `docs/design/ui-registry.md`
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 2. Read docs/phases/phase-2.md and docs/ARCHITECTURE.md. /orch-refine-code introduce AppContainer + ViewModels. New ViewModels are new code: write their tests first.
```

## Phase results
- `assembleDebug`, `testDebugUnitTest` green: 51 tests (new: `MainViewModelTest` 4, `ContactsViewModelTest` 3, `CreateContactUseCaseTest` 3, `ConnectionStatusColorHelperTest` 1, `observeAll` in `ContactRepositoryTest`); shared fakes in `testutil`.
- `AppContainer` (package `di`) replaced static fields in `KEEP_THEM_APP`; `ViewModelFactory` creates `MainViewModel` and `ContactsViewModel` (ADR-11).
- `CreateContactAction` → `usecase/contact/CreateContactUseCase`, `ContactInputValidator` moved there (ADR-10).
- Out of plan, approved by the developer: status colours unified per `design/tokens.md` — `ConnectionStatusColorHelper` is the only status→colour map, `StatusCircleHelper` uses it; `warm_yellow` removed.
- Tooling: `.editorconfig` and the google-java-format hook set to 4 spaces (AOSP).
- Postponed: list row still filled with status colour (backlog in STATUS); add-form ViewModel (phase 4).
- Committed by the developer in 4 commits: refactor / fix / chore / docs.
