# backend/channel — ways to reach a contact

**Packages:** `app/src/main/java/com/example/keepthem/backend/channel/`
**Purpose:** contact channels (table `contact_channels`): type plus handle (phone number, username, link).
**Files:** `ContactChannelRepository`; `ChannelLinks` (URI by type and handle: CALL → `tel:` digits, TELEGRAM → `tg://resolve?domain=` with web fallback `https://t.me/`, VK → `https://vk.com/`, links kept as is, MEET → none); `data/ContactChannelEntity` (`id`, `contact_id` FK CASCADE + index, `type` NOT NULL, `handle` NOT NULL), `data/ContactChannelDao`, `data/ContactChannelMapper`; `domain/ChannelType` (CALL, TELEGRAM, VK, MEET; stored by name — do not rename constants), `domain/ContactChannel` (immutable, type and non-blank handle required).
**Public API:** `ContactChannelRepository.observeForContact(UUID)`, `insertChannel`, `deleteChannelById`; `ChannelLinks.primary(type, handle)`, `fallback(type, handle)`, `isDial(type)`.
**Depends on:** contact/data (FK), repository (`WriteRunner`); Room, androidx.lifecycle.
**Used by:** di (`contactDetailViewModelFactory`, `writeContactExtras` inserts the handles from the add form); interaction (`ChannelType`); contact screen (list).
**Invariants:** a channel always belongs to a contact; deleting the contact deletes its channels.
**Tests:** `androidTest/.../database/DaoV3Test`; `CreateContactExtrasTest`; `backend/channel/ChannelLinksTest` (6).
**Paints UI:** —
**Problems:** —
**Plans:** adding/removing channels on the contact screen; phase 8 — Telegram activity through TDLib (postponed).
**Verified against code:** 2026-10-25, iteration C (ContactChannelDao/Repository.observeAll for row buttons)
