# Notes (backend/note)

**Packages:** `backend/note/` (from `app/src/main/java/com/example/keepthem/`); UI lives on the contact screen ([contact-detail](contact-detail.md)).
**Purpose:** notes about a contact with a reminder date.
**Files:** `backend/note/NoteRepository`; `note/data/NoteEntity` (table `notes`, `contact_id` NOT NULL, FK CASCADE, index), `NoteDao`, `NoteMapper`; `note/domain/Note` (immutable, `create(...)` generates a UUID, title must not be blank). The commented-out `frontend/notes` (`NoteAdapter`, `AddNoteFragment`, `EditNoteFragment`) is deleted in phase 5 (ADR-17); layouts `fragment_add_note.xml`, `fragment_edit_note.xml`, `note_item.xml` are unused.
**Public API:** `NoteRepository.observeForContact(UUID)` — `LiveData<List<Note>>`, earliest reminder first; `insertNote`, `updateNote`, `deleteNoteById` — writes via `WriteRunner`.
**Depends on:** contact/data (FK), repository (`WriteRunner`, `CallbackWrite`); Room, androidx.lifecycle.
**Used by:** di (`AppContainer.saveNoteUseCase()` store, `contactDetailViewModelFactory`, `writeContactExtras`).
**Invariants:** a note always belongs to a contact; deleting the contact deletes its notes.
**Tests:** `androidTest/.../database/DaoV3Test` (round trip, cascade); `usecase/note/SaveNoteUseCaseTest` (4) over the store interface.
**Paints UI:** —
**Problems:** notes without a reminder are stored with `notification_date = 0`; unused note layouts are left in `res/layout`.
**Plans:** — (reminders scheduled by [reminders](reminders.md) since phase 6).
**Verified against code:** 2026-11-01, `NoteDao.observeWithReminder()` / `NoteRepository.observeWithReminder()` (notes with `notification_date > 0`, earliest first) for Home and Contacts; 2026-10-25, iteration D (NoteDao.countById, getUpcoming)
