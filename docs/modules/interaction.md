# backend/interaction — history of contact moments

**Packages:** `app/src/main/java/com/example/keepthem/backend/interaction/`
**Purpose:** history of interactions with a contact (table `interactions`), replaces the v2 JSON column `interaction_checker`.
**Files:** `InteractionRepository`; `data/InteractionEntity` (`id`, `contact_id` FK CASCADE, `timestamp`, `channel` nullable `ChannelType` stored by name, `comment` nullable; index `(contact_id, timestamp)`), `data/InteractionDao`, `data/InteractionMapper`; `domain/Interaction` (immutable, `create(...)` generates a UUID; `start(contactId, timestamp)` writes the entry of a new contact with comment `START_COMMENT` = `keepthem:start`, `isStart()` — no schema change, 2026-10-31).
**Public API:** `InteractionRepository.observeForContact(UUID)` — `LiveData<List<Interaction>>`, newest first; `observeSince(long)` — every contact's interactions at or after a time (statistics, `InteractionDao.observeSince`); `recordInteraction(Interaction, CallbackWrite)` — inserts and raises `contacts.last_interaction` in one `@Transaction` (`InteractionDao.recordInteraction`; an older timestamp does not move the cache back).
**Depends on:** contact/data (FK, `contacts` table), channel/domain (`ChannelType`), repository (`WriteRunner`); Room, androidx.lifecycle.
**Used by:** di (`logInteractionUseCase()` binds `recordInteraction`, `contactDetailViewModelFactory` uses `observeForContact`, `ViewModelFactory` gives `observeSince` to `StatisticsViewModel`); `ContactDao.insertContactWithFirstInteraction`; `ContactRepository.createContact`.
**Invariants:** inserting an interaction and updating `last_interaction` happen in one transaction; a new contact always gets one interaction at its `lastInteraction`, without channel.
**Tests:** `androidTest/.../database/DaoV3Test`, `Migration2To3Test`; `LogInteractionUseCaseTest` (4) over the `Recorder` interface.
**Paints UI:** —
**Problems:** —
**Plans:** phase 7 — channel of the interaction from intents; phase 9 — statistics over history.
**Verified against code:** 2026-10-31 (`Interaction.start` / `isStart`); 2026-10-25, iteration D (undoInteraction restores MAX(previous, newest remaining) in one transaction)
