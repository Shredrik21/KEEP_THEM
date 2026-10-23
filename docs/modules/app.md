# backend (KEEP_THEM_APP)

**Пакеты:** `backend/` (только `KEEP_THEM_APP`) (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** класс Application: в `onCreate` создаёт базу и `ContactRepository`, раздаёт их статическими геттерами.
**Зависимости:** database, repository.
**Проблемы:** статика мешает тестам; статический `DB_EXECUTOR` живёт в Application; лишние импорты `Context`, `ContactDao`, `NoteDao`.
**Планы:** фаза 2 — заменить на `AppContainer` (ручной DI).
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
