# Data model

> Room schema and migration history. Any schema change = new version + hand-written migration + migration test + an entry here.

## Current schema — v2

| Table | Fields | Note |
|---|---|---|
| `contacts` | `id` (UUID, PK), `name`, `threshold_days`, `last_interaction`, `interaction_checker` (JSON `List<String>`) | `last_interaction` is set only on creation |
| ~~`notes`~~ | — | class `Note` exists but is not registered in `@Database`, no `contact_id` |

Migrations: none, `fallbackToDestructiveMigration`, `exportSchema` off.

DAO `ContactDao`: synchronous CRUD methods (called from the repository IO executor) and `observeAll(): LiveData<List<ContactEntity>>` (`SELECT * FROM contacts`, phase 2) — Room re-emits the list on every table change. Schema unchanged.

## Target schema — v3 (phase 3)

| Table | Fields | Relation |
|---|---|---|
| `contacts` | `id` PK, `name`, `threshold_days`, `last_interaction` (cache) | — |
| `interactions` | `id` PK, `contact_id` FK, `timestamp`, `channel`, `comment` | N:1 contacts, CASCADE, index `(contact_id, timestamp)` |
| `notes` | `id` PK, `contact_id` FK NOT NULL, `title`, `description`, `notification_date` | N:1 contacts, CASCADE |
| `contact_channels` | `id` PK, `contact_id` FK, `type` (CALL/TELEGRAM/VK/MEET), `handle` | N:1 contacts, CASCADE |

`last_interaction` is updated in the same `@Transaction` as the insert into `interactions`, so status is computed without a JOIN.

## Migration history

| Version | Phase | What changed | Test |
|---|---|---|---|
| 1 → 2 | before the plan | <!-- TODO: restore if it matters --> | none |
| 2 → 3 | 3 | interactions, notes(contact_id), contact_channels; move JSON history | `MigrationTestHelper` |
