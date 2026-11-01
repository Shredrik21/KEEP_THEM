# Data model

> Room schema and migration history. Any schema change = new version + hand-written migration + migration test + an entry here.
> Schemas are exported to `app/schemas/com.example.keepthem.backend.database.KEEP_THEM_DATABASE/{N}.json` (`exportSchema = true`).

## Current schema — v3 (phase 3)

| Table | Fields | Relation |
|---|---|---|
| `contacts` | `id` TEXT PK, `name`, `last_interaction` NOT NULL (cache), `threshold_days` NOT NULL | — |
| `interactions` | `id` PK, `contact_id` NOT NULL, `timestamp` NOT NULL, `channel` (nullable, `ChannelType` name), `comment` (nullable) | N:1 contacts, FK CASCADE, index `(contact_id, timestamp)` |
| `notes` | `id` PK, `contact_id` NOT NULL, `title`, `description`, `notification_date` NOT NULL | N:1 contacts, FK CASCADE, index `contact_id` |
| `contact_channels` | `id` PK, `contact_id` NOT NULL, `type` NOT NULL (CALL/TELEGRAM/VK/MEET by name), `handle` NOT NULL | N:1 contacts, FK CASCADE, index `contact_id` |

`last_interaction` is a cache: `InteractionDao.recordInteraction` inserts into `interactions` and raises `last_interaction` in one `@Transaction`, so status is computed without a JOIN (ADR-14). A new contact is written together with its first interaction in one `@Transaction` (`ContactRepository.createContact`).

Enum values (`ChannelType`) are stored by name: renaming a constant needs a migration.

**Creation entry mark (2026-10-31, no schema change).** The interaction written together with a new contact has `channel` NULL and `comment` = `keepthem:start` (`Interaction.START_COMMENT`, `Interaction.start(...)`, `isStart()`); it is not a talk for the statistics, and the contact history shows it as «Добавили в контакты». Entries written before this version have no mark: before the moment kept in SharedPreferences `app`, key `start_marks_since` (long, epoch ms, set on the first run of this version by `AppSettings.startMarksSince(now)` from `AppContainer`), the earliest interaction of a contact with `channel` and `comment` NULL is taken for its creation entry (`Statistics.unmarkedStarts`). Changing the mark string needs a data migration.

## v2 history format (for the record)

`contacts.interaction_checker` held a Gson JSON `List<String>`. v2 code never added items (always `[]` or null). `Migration2To3` rules: numeric item → interaction at that timestamp; text item → comment at `last_interaction`; empty, null or broken JSON → one interaction at `last_interaction`. Broken JSON never fails the migration.

## Migration history

| Version | Phase | What changed | Test |
|---|---|---|---|
| 1 → 2 | before the plan | <!-- TODO: restore if it matters --> | none |
| 2 → 3 | 3 | new tables `interactions`, `notes(contact_id)`, `contact_channels`; JSON history moved to `interactions`; `contacts` rebuilt without `interaction_checker`; `fallbackToDestructiveMigration` removed | `Migration2To3Test` (`MigrationTestHelper`, device) |
