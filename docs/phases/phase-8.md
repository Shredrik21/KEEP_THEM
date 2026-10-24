# Phase 8 — Telegram via TDLib

**Status:** ⏸ (postponed 2026-10-24: needs `api_id`/`api_hash` and the developer's answer on TDLib functions; see STATUS "Отложено") · **Size:** XL · **Command:** `/orch-add-feature ×3` · **Started:** — · **Closed:** —

## Goal
After chatting in Telegram the contact's status changes by itself.

## Before start
Developer's answer: which TDLib functions are needed; readiness of `tdlib-jna-android` (HightLights.txt item 2).

## Scope
- [ ] 8a: Gradle module `:telegram` behind `MessengerActivitySource`, build the wrapper, `api_id`/`api_hash` in `local.properties`
- [ ] 8b: login phone → code → 2FA, authorization state
- [ ] 8c: `TelegramActivitySource` reads the last message date → `LogInteractionUseCase`

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| `:telegram` (new Gradle module) | card `modules/telegram.md` from `templates/module.md` |
| `backend/interaction` | receives events from `MessengerActivitySource` |
| [LIBRARIES.md](../LIBRARIES.md), [DECISIONS.md](../DECISIONS.md) | TDLib wrapper, ADR-3 |

## Tests
Unit tests with a fake adapter; manual login run on the phone

## Definition of Done (DoD)
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] UI decisions recorded in `docs/design/ui-registry.md`
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 8a. Read docs/phases/phase-8.md; create docs/modules/telegram.md from docs/templates/module.md. /orch-add-feature :telegram module skeleton behind MessengerActivitySource; app must build without it.
```

## Phase results
<!-- Filled in at the end of the phase. -->
