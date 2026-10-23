# Модель данных

> Схема Room и история миграций. Любое изменение схемы = новая версия + ручная миграция + тест миграции + запись здесь.

## Текущая схема — v2

| Таблица | Поля | Примечание |
|---|---|---|
| `contacts` | `id` (UUID, PK), `name`, `threshold_days`, `last_interaction`, `interaction_checker` (JSON `List<String>`) | `last_interaction` задаётся только при создании |
| ~~`notes`~~ | — | класс `Note` есть, но не зарегистрирован в `@Database`, нет `contact_id` |

Миграции: нет, `fallbackToDestructiveMigration`, `exportSchema` выключен.

## Целевая схема — v3 (фаза 3)

| Таблица | Поля | Связь |
|---|---|---|
| `contacts` | `id` PK, `name`, `threshold_days`, `last_interaction` (кэш) | — |
| `interactions` | `id` PK, `contact_id` FK, `timestamp`, `channel`, `comment` | N:1 contacts, CASCADE, индекс `(contact_id, timestamp)` |
| `notes` | `id` PK, `contact_id` FK NOT NULL, `title`, `description`, `notification_date` | N:1 contacts, CASCADE |
| `contact_channels` | `id` PK, `contact_id` FK, `type` (CALL/TELEGRAM/VK/MEET), `handle` | N:1 contacts, CASCADE |

`last_interaction` обновляется в той же `@Transaction`, что и вставка в `interactions`, поэтому статус считается без JOIN.

## История миграций

| Версия | Фаза | Что изменилось | Тест |
|---|---|---|---|
| 1 → 2 | до плана | <!-- TODO: восстановить, если важно --> | нет |
| 2 → 3 | 3 | interactions, notes(contact_id), contact_channels; перенос JSON-истории | `MigrationTestHelper` |
