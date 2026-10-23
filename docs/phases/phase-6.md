# Phase 6 — Reminders

**Status:** ⬜ · **Size:** M · **Command:** `/orch-add-feature` · **Started:** — · **Closed:** —

## Goal
A notification arrives when a contact cools down.

## Before start
Decide the reminder rules (CHILLY, COLD or a digest).

## Scope
- [ ] PeriodicWork every 12–24 h → grouped notification
- [ ] note `notification_date` → OneTimeWork
- [ ] notification channel, `POST_NOTIFICATIONS` on API 33+
- [ ] tap on notification → contact screen (deep link)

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
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] UI decisions recorded in `docs/design/ui-registry.md`
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 6. Read docs/phases/phase-6.md. /orch-add-feature reminders via WorkManager.
```

## Phase results
<!-- Filled in at the end of the phase. -->
