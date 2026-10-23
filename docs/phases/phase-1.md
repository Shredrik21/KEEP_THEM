# Phase 1 — Correct data layer and first tests

**Status:** ✅ · **Size:** S · **Command:** `/orch-fix-defect` · **Started:** 2026-10-23 · **Closed:** 2026-10-23

## Goal
The repository does not crash the UI; key domain rules are covered by tests.

## Before start
Phase 0 closed.

## Scope
- [x] `ContactRepository`: read results → main thread
- [x] remove the nested `io.execute` in `deleteContact`
- [x] fix the null check in `mapAll`
- [x] null check of `thresholdDays` in `CreateContactAction`, extract `ContactInputValidator`
- [x] JUnit: status bounds 80/40/0 %, `Contact` constructor, validator, `ContactMapper`, `RoomTypeConverter`

## Out of scope
- LiveData/ViewModel (phase 2), migrations (phase 3), UI and navigation

## Affected files and modules
| Module | What changes |
|---|---|
| [repository](../modules/repository.md) | callbacks on main thread, `deleteContact`, `mapAll` |
| [actions](../modules/actions.md) | `CreateContactAction`, new `ContactInputValidator` |
| [contact-domain](../modules/contact-domain.md) | status and constructor tests |
| [contact-data](../modules/contact-data.md) | `ContactMapper` tests |
| [database](../modules/database.md) | `RoomTypeConverter` tests |

## Tests
`./gradlew :app:testDebugUnitTest` (~25 tests)

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 1. Read docs/phases/phase-1.md. /orch-fix-defect repository threading bugs, then add JUnit coverage for domain status rules and validation.
```

## Phase results
- `assembleDebug`, `testDebugUnitTest` green: 38 tests (`ContactTest` 13, `ContactInputValidatorTest` 11, `ContactRepositoryTest` 5, `ContactMapperTest` 4, `RoomTypeConverterTest` 4). Repository tests reproduced all three bugs before the fix.
- ADR-9: the main thread is passed to `ContactRepository` as an `Executor` (testable without Robolectric), so the `Executor` import stays.
- Debt: the "invalid UUID" branch in `RoomTypeConverter` is not covered (calls `android.util.Log`); close when moving to Robolectric or a logger wrapper.
- The formatter hook reformats Java to 2 spaces; the thread restored 4. Check the hook settings.
- Commits prepared for the developer: fix / refactor / test / docs.
