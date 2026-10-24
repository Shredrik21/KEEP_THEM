# Notes (backend/note + frontend/notes)

**Packages:** `backend/note/`, `frontend/notes/` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** notes about a contact with a reminder date.
**Files:** `backend/note/NoteRepository`; `note/data/NoteEntity` (table `notes`, `contact_id` NOT NULL, FK CASCADE, index), `NoteDao`, `NoteMapper`; `note/domain/Note` (immutable, `create(...)` generates a UUID, title must not be blank); `frontend/notes/NoteAdapter`, `ui/AddNoteFragment`, `ui/EditNoteFragment`. Old `backend/entities/Note`, `NoteDao` are deleted.
**Public API:** `NoteRepository.observeForContact(UUID)` — `LiveData<List<Note>>`, earliest reminder first; `insertNote`, `updateNote`, `deleteNoteById` — writes via `WriteRunner`.
**Depends on:** contact/data (FK), repository (`WriteRunner`, `CallbackWrite`); Room, androidx.lifecycle.
**Used by:** di (`AppContainer.getNoteRepository()`); `NoteAdapter` → `note/domain/Note`.
**Invariants:** a note always belongs to a contact; deleting the contact deletes its notes.
**Tests:** `androidTest/.../database/DaoV3Test` (round trip, cascade). Repository is untested (no callers yet).
**Paints UI:** —
**Problems:** both fragments are fully commented out and would not compile; `NoteAdapter` is unused, the listener does not reach created holders.
**Plans:** phase 5c — notes CRUD UI on top of `NoteRepository`; phase 6 — reminders from `notification_date`.
**Verified against code:** 2026-10-24, phase 3. Status is in [MODULES.md](../MODULES.md).
