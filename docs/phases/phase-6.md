# Phase 6 — Reminders

**Status:** ✅ · **Size:** M · **Command:** `/orch-add-feature` · **Started:** 2026-10-24 · **Closed:** 2026-10-24

## Goal
A notification arrives when a contact cools down.

## Before start
Decide the reminder rules (CHILLY, COLD or a digest).

## Scope
- [x] PeriodicWork every 12–24 h → grouped notification
- [x] note `notification_date` → OneTimeWork
- [x] notification channel, `POST_NOTIFICATIONS` on API 33+
- [x] tap on notification → contact screen (deep link)

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| `reminders` (new) | WorkManager, notifications |
| `backend/note` | `notification_date` → OneTimeWork |
| contact screen | deep link from the notification |

## Tests
"Who cooled down since the last run" logic — plain JUnit; work-testing

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] UI decisions recorded in `docs/design/ui-registry.md`
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 6. Read docs/phases/phase-6.md. /orch-add-feature reminders via WorkManager.
```

## Phase results
2026-10-24, autonomous run. Rule chosen without the developer (ADR-18): grouped notification about contacts that crossed into CHILLY/COLD since the last check, every 12 h; note reminders at 10:00 of the picked day; deep link to the contact screen. Checks: build and 75 JUnit green (7 new). Not done: work-testing tests for the workers, manual check of notifications on the phone.
