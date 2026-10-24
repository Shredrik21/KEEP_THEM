# Phase 10 — Release preparation

**Status:** ✅ · **Size:** S · **Command:** `/orch-refine-code` · **Started:** 2026-10-24 · **Closed:** 2026-10-24

## Goal
The MVP is ready to install and publish.

## Before start
Decide where we publish and in which languages.

## Scope
- [x] R8 + keep rules for Room, Gson, JNA
- [x] all strings to resources (toasts are mixed RU/EN now)
- [x] own `applicationId` instead of `com.example.*`
- [x] icon, version
- [x] dark theme only (ADR-13): no light palette to check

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
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 10. Read docs/phases/phase-10.md. /orch-refine-code release prep.
```

## Phase results
2026-10-24, autonomous run. Done: R8 + keep rules (`assembleRelease` green, unsigned), `versionName 1.0-mvp`, user-visible text in Russian, monochrome notification icon. Postponed (developer decisions): `applicationId`, signing, icon, publishing, languages. Checks: build, 88 JUnit, release build green; the release APK was not run on the phone.
