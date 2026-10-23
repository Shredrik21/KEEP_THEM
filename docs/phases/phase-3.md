# Phase 3 — Schema v3: history, notes, channels

**Status:** ⬜ · **Size:** L · **Command:** `/orch-add-feature` · **Started:** — · **Closed:** —

## Goal
v2 data survives the upgrade to v3; there are tables for history, notes and channels.

## Before start
Phase 2 closed. Phone connected via adb.

## Scope
- [ ] `InteractionEntity`, `NoteEntity(contactId)`, `ContactChannel`; domain `Interaction`, `Note`; DAOs, mappers, repositories
- [ ] `Migration(2,3)` moving the JSON history
- [ ] `exportSchema = true`, `room.schemaLocation`
- [ ] remove `fallbackToDestructiveMigration`

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| [contact-data](../modules/contact-data.md) | history moves to table `interactions` |
| [database](../modules/database.md) | v3, `Migration(2,3)`, `exportSchema` |
| [notes](../modules/notes.md) | → new module `backend/note` with `contact_id` |
| new `backend/interaction`, `backend/channel` | cards from `templates/module.md` |
| [DATA_MODEL.md](../DATA_MODEL.md) | schema v3 |

## Tests
Migration test `MigrationTestHelper` (androidTest), DAO tests on in-memory Room

## Definition of Done (DoD)
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 3. Read docs/phases/phase-3.md and docs/DATA_MODEL.md. Phone is connected via adb (check: adb devices). /orch-add-feature schema v3 with hand-written Migration(2,3) and MigrationTestHelper test.
```

## Phase results
<!-- Filled in at the end of the phase. -->
