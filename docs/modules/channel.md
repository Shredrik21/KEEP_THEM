# backend/channel — ways to reach a contact

**Packages:** `app/src/main/java/com/example/keepthem/backend/channel/`
**Purpose:** contact channels (table `contact_channels`): type plus handle (phone number, username, link).
**Files:** `ContactChannelRepository`; `data/ContactChannelEntity` (`id`, `contact_id` FK CASCADE + index, `type` NOT NULL, `handle` NOT NULL), `data/ContactChannelDao`, `data/ContactChannelMapper`; `domain/ChannelType` (CALL, TELEGRAM, VK, MEET; stored by name — do not rename constants), `domain/ContactChannel` (immutable, type and non-blank handle required).
**Public API:** `ContactChannelRepository.observeForContact(UUID)` — `LiveData<List<ContactChannel>>`; `insertChannel`, `deleteChannelById` — writes via `WriteRunner`.
**Depends on:** contact/data (FK), repository (`WriteRunner`); Room, androidx.lifecycle.
**Used by:** di (`contactDetailViewModelFactory`, `writeContactExtras` inserts the handles from the add form); interaction (`ChannelType`); contact screen (list).
**Invariants:** a channel always belongs to a contact; deleting the contact deletes its channels.
**Tests:** `androidTest/.../database/DaoV3Test`; `CreateContactExtrasTest` (handles from the form).
**Paints UI:** —
**Problems:** —
**Plans:** phase 7 — intents per channel; adding/removing channels on the contact screen.
**Verified against code:** 2026-10-24, phase 5
