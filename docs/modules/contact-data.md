# backend/contact/data — storing contacts in Room

**Packages:** `app/src/main/java/com/example/keepthem/backend/contact/data/`
**Purpose:** storing contacts in Room.
**Files:** `ContactEntity` (table `contacts`: `id`, `name`, `last_interaction`, `threshold_days`), `ContactDao`, `ContactMapper`.
**Public API:** `ContactDao.observeAll()` — `LiveData<List<ContactEntity>>`; `getAllContacts`, `getContactById`, `insertContact`, `insertInteraction`, `insertContactWithFirstInteraction` (`@Transaction`), `updateContact`, `deleteContact`, `deleteContactById` — synchronous; `ContactMapper.toDomain`, `toEntity`.
**Depends on:** contact/domain, interaction/data (`InteractionEntity`); Room, androidx.lifecycle (LiveData).
**Used by:** repository, database.
**Invariants:** synchronous DAO methods are called only from the IO thread (via `ContactRepository`); `last_interaction` is a cache of the newest row in `interactions`; deleting a contact deletes its interactions, notes and channels by FK CASCADE.
**Tests:** `ContactMapperTest` (2): fields, round trip. DAO: `androidTest/.../database/DaoV3Test` (first interaction, cascade).
**Paints UI:** —
**Problems:** `toDomain` has no null check for the entity itself.
**Plans:** phase 5 — contact screen (`getContactById`, `updateContact`).
**Verified against code:** 2026-10-24, phase 3
