# Phase 5 — Core features

**Status:** ⬜ · **Size:** L · **Command:** `/orch-add-feature ×4` · **Started:** — · **Closed:** —

## Goal
A contact's status "warms up" after a check-in; notes work.

## Before start
Phases 3–4 closed.

## Scope
- [ ] 5a: contact screen — status, history, notes, edit/delete
- [ ] 5b: "I contacted them" → `LogInteractionUseCase` (channel + comment), updates `lastInteraction`
- [ ] 5c: notes CRUD (revive `AddNoteFragment`/`EditNoteFragment`)
- [ ] 5d: add form — notes and channel handles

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
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] UI decisions recorded in `docs/design/ui-registry.md`
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 5b. Read docs/phases/phase-5.md (section 5b). /orch-add-feature "I contacted them" interaction logging.
```

## Phase results
<!-- Filled in at the end of the phase. -->
