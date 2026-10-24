# Phase 9 — Statistics and settings

**Status:** ✅ · **Size:** M · **Command:** `/orch-add-feature` · **Started:** 2026-10-24 · **Closed:** 2026-10-24

## Goal
Empty screens are filled, greetings are dynamic.

## Before start
Phases 5–6 closed.

## Scope
- [x] statistics: distribution by status, contacts over a period, "who has been missing for long"
- [x] settings: default limit, reminder frequency/time, notifications on/off
- [x] dynamic greetings via `WelcomeMessageHelper` (HightLights.txt item 3)

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| [screens-stub](../modules/screens-stub.md) | fill statistics and settings |
| [screen-main](../modules/screen-main.md) | `WelcomeMessageHelper` |
| `reminders` | frequency and time settings |

## Tests
Statistics aggregates on fixtures

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] UI decisions recorded in `docs/design/ui-registry.md`
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 9. Read docs/phases/phase-9.md. /orch-add-feature statistics and settings.
```

## Phase results
2026-10-24, autonomous run. Statistics page (`Statistics`, `StatisticsViewModel`), settings page (`AppSettings`, reminders switch and period), dynamic greetings (`WelcomeMessages`), default limit prefilled in the add form. Checks: build and 88 JUnit green (7 new). Not done: charts, manual check on the phone.
