# Phase 9 — Statistics and settings

**Status:** ⬜ · **Size:** M · **Command:** `/orch-add-feature` · **Started:** — · **Closed:** —

## Goal
Empty screens are filled, greetings are dynamic.

## Before start
Phases 5–6 closed.

## Scope
- [ ] statistics: distribution by status, contacts over a period, "who has been missing for long"
- [ ] settings: default limit, reminder frequency/time, notifications on/off
- [ ] dynamic greetings via `WelcomeMessageHelper` (HightLights.txt item 3)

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
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] UI decisions recorded in `docs/design/ui-registry.md`
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 9. Read docs/phases/phase-9.md. /orch-add-feature statistics and settings.
```

## Phase results
<!-- Filled in at the end of the phase. -->
