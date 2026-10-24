# Phase 7 — Channels via intents

**Status:** ✅ · **Size:** S · **Command:** `/orch-add-feature` · **Started:** 2026-10-24 · **Closed:** 2026-10-24

## Goal
Call, Telegram and VK buttons open the right app.

## Before start
Phase 5 closed.

## Scope
- [x] CALL → `ACTION_DIAL`, TELEGRAM → `tg://resolve?domain=` / `https://t.me/`, VK → `https://vk.com/`, MEET — manual check-in
- [x] on return, ask "did you talk?" → history entry

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| `backend/channel` | building the Intent by channel type |
| contact screen | channel buttons, "did you talk?" question |
| `backend/interaction` | history entry |

## Tests
Building the Intent by channel type and handle

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] UI decisions recorded in `docs/design/ui-registry.md`
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 7. Read docs/phases/phase-7.md. /orch-add-feature channel intents.
```

## Phase results
2026-10-24, autonomous run. `ChannelLinks` + `ChannelLauncher`; channel rows on the contact screen open the app, on return the user confirms and the interaction is logged with that channel; MEET is logged by hand. Checks: build and 81 JUnit green (6 new). Not done: manual check with real apps on the phone.
