# Фаза 3 — Схема v3: история, заметки, каналы

**Статус:** ⬜ · **Размер:** L · **Команда:** `/orch-add-feature` · **Начата:** — · **Закрыта:** —

## Цель
Данные v2 переживают обновление до v3; есть таблицы для истории, заметок и каналов.

## До старта
Фаза 2 закрыта. Телефон подключён по adb.

## Объём
- [ ] `InteractionEntity`, `NoteEntity(contactId)`, `ContactChannel`; domain `Interaction`, `Note`; DAO, мапперы, репозитории
- [ ] `Migration(2,3)` с переносом JSON-истории
- [ ] `exportSchema = true`, `room.schemaLocation`
- [ ] убрать `fallbackToDestructiveMigration`

## Вне объёма
- <!-- уточнить в начале фазы -->

## Затрагиваемые файлы и модули
| Модуль | Что меняется |
|---|---|
| [contact-data](../modules/contact-data.md) | история уходит в таблицу `interactions` |
| [database](../modules/database.md) | v3, `Migration(2,3)`, `exportSchema` |
| [notes](../modules/notes.md) | → новый модуль `backend/note` с `contact_id` |
| новые `backend/interaction`, `backend/channel` | карточки по `templates/module.md` |
| [DATA_MODEL.md](../DATA_MODEL.md) | схема v3 |

## Тесты
Тест миграции `MigrationTestHelper` (androidTest), DAO-тесты на in-memory Room

## Критерии готовности (DoD)
- [ ] Команда проверки зелёная
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [ ] Новые решения записаны в DECISIONS.md
- [ ] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 3. Read docs/phases/phase-3.md and docs/DATA_MODEL.md. Phone is connected via adb (check: adb devices). /orch-add-feature schema v3 with hand-written Migration(2,3) and MigrationTestHelper test.
```

## Итоги фазы
<!-- Заполняется в конце фазы. -->
