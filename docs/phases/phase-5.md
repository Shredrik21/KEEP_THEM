# Phase 5 — Core features

**Status:** ✅ · **Size:** L · **Command:** `/orch-add-feature ×4` · **Started:** 2026-10-24 · **Closed:** 2026-10-24

## Goal
A contact's status "warms up" after a check-in; notes work.

## Before start
Phases 3–4 closed.

## Scope
- [x] 5a: contact screen — status, history, notes, edit/delete
- [x] 5b: "I contacted them" → `LogInteractionUseCase` (channel + comment), updates `lastInteraction`
- [x] 5c: notes CRUD (revive `AddNoteFragment`/`EditNoteFragment`)
- [x] 5d: add form — notes and channel handles

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| contact screen (new) | 5a: card from `templates/module.md` |
| `backend/interaction` | 5b: `LogInteractionUseCase` |
| [notes](../modules/notes.md) / `backend/note` | 5c: notes CRUD |
| [screen-add-contact](../modules/screen-add-contact.md), `backend/channel` | 5d: notes and channels in the form |

## Tests
JUnit for use cases, contact screen ViewModel

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] UI decisions recorded in `docs/design/ui-registry.md`
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 5b. Read docs/phases/phase-5.md (section 5b). /orch-add-feature "I contacted them" interaction logging.
```

## Phase results
2026-10-24, autonomous run. 5a contact screen (`frontend/contact_detail`), 5b `LogInteractionUseCase` (status warms up through `recordInteraction`), 5c notes CRUD inline on the contact screen (old commented-out note fragments deleted, ADR-17), 5d channel handles and notes in the add form (`CreateContactUseCase` + `ExtrasWriter`). Checks: build and 68 JUnit green (17 new). Not done: manual check on the phone; channel picker for "I contacted them" goes to phase 7.
