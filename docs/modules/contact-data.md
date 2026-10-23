# backend/contact/data

**Пакеты:** `backend/contact/data/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** хранение контактов в Room.
**Файлы:** `ContactEntity` (таблица `contacts`), `ContactDao`, `ContactMapper`.
**Зависимости:** contact/domain; Room.
**Проблемы:** поле `interactionHistory` лежит в колонке `interaction_checker`; история — JSON-список строк; `toDomain` без null-проверки; DAO синхронный, без `LiveData`.
**Планы:** фаза 2 — `observeAll(): LiveData`; фаза 3 — история в отдельной таблице `interactions`.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
