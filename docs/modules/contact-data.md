# backend/contact/data

**Пакеты:** `backend/contact/data/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** хранение контактов в Room.
**Файлы:** `ContactEntity` (таблица `contacts`), `ContactDao`, `ContactMapper`.
**Зависимости:** contact/domain; Room.
**Проблемы:** поле `interactionHistory` лежит в колонке `interaction_checker`; история — JSON-список строк; `toDomain` без null-проверки самой сущности; DAO синхронный, без `LiveData`.
**Тесты:** `ContactMapperTest` (4): поля, круговое преобразование, null-история, независимая копия. DAO не тестируется (нужен инструментальный тест).
**Планы:** фаза 2 — `observeAll(): LiveData`; фаза 3 — история в отдельной таблице `interactions`.
**Сверено с кодом:** 2026-10-23, фаза 1. Статус — в [MODULES.md](../MODULES.md).
