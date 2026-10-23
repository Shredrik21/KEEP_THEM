# Phase 7 — Channels via intents

**Status:** ⬜ · **Size:** S · **Command:** `/orch-add-feature` · **Started:** — · **Closed:** —

## Goal
Call, Telegram and VK buttons open the right app.

## Before start
Phase 5 closed.

## Scope
- [ ] CALL → `ACTION_DIAL`, TELEGRAM → `tg://resolve?domain=` / `https://t.me/`, VK → `https://vk.com/`, MEET — manual check-in
- [ ] on return, ask "did you talk?" → history entry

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
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] UI decisions recorded in `docs/design/ui-registry.md`
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 7. Read docs/phases/phase-7.md. /orch-add-feature channel intents.
```

## Phase results
<!-- Filled in at the end of the phase. -->
