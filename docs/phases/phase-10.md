# Phase 10 — Release preparation

**Status:** ⬜ · **Size:** S · **Command:** `/orch-refine-code` · **Started:** — · **Closed:** —

## Goal
The MVP is ready to install and publish.

## Before start
Decide where we publish and in which languages.

## Scope
- [ ] R8 + keep rules for Room, Gson, JNA
- [ ] all strings to resources (toasts are mixed RU/EN now)
- [ ] own `applicationId` instead of `com.example.*`
- [ ] icon, version
- [ ] dark theme only (ADR-13): no light palette to check

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| all modules | strings to resources |
| [app](../modules/app.md) | `applicationId`, icon, version |
| [LIBRARIES.md](../LIBRARIES.md) | R8 and keep rules |

## Tests
2–3 end-to-end Espresso scenarios, `lintDebug` without errors

## Definition of Done (DoD)
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 10. Read docs/phases/phase-10.md. /orch-refine-code release prep.
```

## Phase results
<!-- Filled in at the end of the phase. -->
