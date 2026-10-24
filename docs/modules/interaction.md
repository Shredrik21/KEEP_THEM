# backend/interaction — history of contact moments

**Packages:** `app/src/main/java/com/example/keepthem/backend/interaction/`
**Purpose:** history of interactions with a contact (table `interactions`), replaces the v2 JSON column `interaction_checker`.
**Files:** `InteractionRepository`; `data/InteractionEntity` (`id`, `contact_id` FK CASCADE, `timestamp`, `channel` nullable `ChannelType` stored by name, `comment` nullable; index `(contact_id, timestamp)`), `data/InteractionDao`, `data/InteractionMapper`; `domain/Interaction` (immutable, `create(...)` generates a UUID).
**Public API:** `InteractionRepository.observeForContact(UUID)` — `LiveData<List<Interaction>>`, newest first; `recordInteraction(Interaction, CallbackWrite)` — inserts and raises `contacts.last_interaction` in one `@Transaction` (`InteractionDao.recordInteraction`; an older timestamp does not move the cache back).
**Depends on:** contact/data (FK, `contacts` table), channel/domain (`ChannelType`), repository (`WriteRunner`); Room, androidx.lifecycle.
**Used by:** di (`AppContainer.getInteractionRepository()`); `ContactDao.insertContactWithFirstInteraction` (via `InteractionEntity`); `ContactRepository.createContact`.
**Invariants:** inserting an interaction and updating `last_interaction` happen in one transaction; a new contact always gets one interaction at its `lastInteraction`, without channel.
**Tests:** `androidTest/.../database/DaoV3Test` (order, cache raise, FK, cascade); `Migration2To3Test` (history from v2). Repository is untested (no callers yet).
**Paints UI:** —
**Problems:** —
**Plans:** phase 5 — history UI and `LogInteractionUseCase` on top of `recordInteraction`.
**Verified against code:** 2026-10-24, phase 3
