# Phase 2 — MVVM and DI foundation

**Status:** ⬜ · **Size:** M · **Command:** `/orch-refine-code` · **Started:** — · **Closed:** —

## Goal
The main screen and the contact list work on real data.

## Before start
Phase 1 closed (tests protect the refactoring).

## Scope
- [ ] `AppContainer` instead of static fields in `KEEP_THEM_APP`
- [ ] `ContactDao.observeAll(): LiveData`, `repository.observeAll()`
- [ ] `MainViewModel`: counters by `ConnectionStatus` instead of 15/16/13/1
- [ ] `ContactsViewModel` + `ContactAdapter` on ListAdapter/DiffUtil

## Out of scope
- <!-- clarify at the start of the phase -->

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
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] UI decisions recorded in `docs/design/ui-registry.md`
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 2. Read docs/phases/phase-2.md and docs/ARCHITECTURE.md. /orch-refine-code introduce AppContainer + ViewModels. New ViewModels are new code: write their tests first.
```

## Phase results
<!-- Filled in at the end of the phase. -->
