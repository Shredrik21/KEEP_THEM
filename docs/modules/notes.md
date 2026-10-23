# Notes (backend/entities + frontend/notes)

**Packages:** `backend/entities/`, `frontend/notes/` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** notes with a reminder date.
**Files:** `backend/entities/Note`, `NoteDao`; `frontend/notes/NoteAdapter`, `ui/AddNoteFragment`, `ui/EditNoteFragment`.
**Depends on:** Room; `NoteAdapter` → `Note`.
**Problems:** `Note` is not in `@Database`, the table is not created, no `contact_id`; both fragments are fully commented out and would not compile (missing repository methods and constructor, DB on the main thread); `NoteAdapter` is unused, the listener does not reach created holders.
**Plans:** phase 3 — `backend/note` with `contact_id`; phase 5c — notes CRUD from scratch.
**Verified against code:** 2026-10-23, phase 0b (after the refactoring cleanup). Status is in [MODULES.md](../MODULES.md).
