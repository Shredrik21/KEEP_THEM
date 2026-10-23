# backend/contact/data — storing contacts in Room

**Packages:** `app/src/main/java/com/example/keepthem/backend/contact/data/`
**Purpose:** storing contacts in Room.
**Files:** `ContactEntity` (table `contacts`), `ContactDao`, `ContactMapper`.
**Public API:** `ContactDao.observeAll()` — `LiveData<List<ContactEntity>>`; `getAllContacts`, `getContactById`, `insertContact`, `updateContact`, `deleteContact`, `deleteContactById` — synchronous; `ContactMapper.toDomain`, `toEntity`.
**Depends on:** contact/domain; Room, androidx.lifecycle (LiveData).
**Used by:** repository.
**Invariants:** synchronous DAO methods are called only from the IO thread (via `ContactRepository`); Room runs `observeAll` on its own thread.
**Tests:** `ContactMapperTest` (4): fields, round trip, null history, independent copy. DAO is untested (needs an instrumented test).
**Problems:** field `interactionHistory` is stored in column `interaction_checker`; history is a JSON list of strings; `toDomain` has no null check for the entity itself.
**Plans:** phase 3 — history in a separate `interactions` table, instrumented DAO tests.
**Verified against code:** 2026-10-23, phase 2
