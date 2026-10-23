# backend/database

**Пакеты:** `backend/database/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** Room-база `keep_them_database`.
**Файлы:** `KEEP_THEM_DATABASE` (v2, сущность только `ContactEntity`), `RoomTypeConverter` (список ↔ JSON через Gson, UUID ↔ String).
**Зависимости:** contact/data; Room, Gson.
**Проблемы:** `fallbackToDestructiveMigration()` стирает данные (TODO от 26.08.2026); схема не экспортируется; поле `instance` публичное; конвертер UUID при ошибке возвращает null для `@NonNull` ключа; `NoteDao` не зарегистрирован.
**Планы:** фаза 3 — схема v3, ручная миграция, `exportSchema`.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
