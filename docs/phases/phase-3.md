# Phase 3 — Schema v3: history, notes, channels

**Status:** ✅ · **Size:** L · **Command:** `/orch-add-feature` · **Started:** 2026-10-23 · **Closed:** 2026-10-24

## Goal
v2 data survives the upgrade to v3; there are tables for history, notes and channels.

## Before start
Phase 2 closed. Phone connected via adb.

## Scope
- [x] `InteractionEntity`, `NoteEntity(contactId)`, `ContactChannel`; domain `Interaction`, `Note`; DAOs, mappers, repositories
- [x] `Migration(2,3)` moving the JSON history
- [x] `exportSchema = true`, `room.schemaLocation`
- [x] remove `fallbackToDestructiveMigration`

## Out of scope
- UI for history, notes and channels (phase 5); channel intents (phase 7); AddContact redesign (backlog)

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
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 3. Read docs/phases/phase-3.md and docs/DATA_MODEL.md. Phone is connected via adb (check: adb devices). /orch-add-feature schema v3 with hand-written Migration(2,3) and MigrationTestHelper test.
```

## Phase results
- Schema v3: `interactions`, `notes(contact_id)`, `contact_channels`, FK CASCADE, index `(contact_id, timestamp)`; `Migration2To3`; `fallbackToDestructiveMigration` removed; schemas `2.json`, `3.json` exported.
- New packages `backend/interaction`, `backend/note`, `backend/channel`; `WriteRunner` in `repository`; old `backend/entities` deleted.
- `CreateContactUseCase` → `ContactRepository.createContact`: contact + first interaction in one transaction (ADR-14).
- Tests: JVM 51 green (new `InteractionHistoryParserTest` 5); on the phone `Migration2To3Test` 2 + `DaoV3Test` 5 green via `am instrument` (ADR-15).
- Phone: v3 installed over v2 with data, starts without a crash; the developer checked and committed.
- Deviation: Room 2.6.1 → 2.7.2; `room-testing` added.
- Debt: interaction, note and channel repositories have no callers until phase 5; the `last_interaction` cache never goes down.
- Working file (outside git): `docs/reviews/phase-3.md`.
