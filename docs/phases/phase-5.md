# Фаза 5 — Ядро фич

**Статус:** ⬜ · **Размер:** L · **Команда:** `/orch-add-feature ×4` · **Начата:** — · **Закрыта:** —

## Цель
Статус контакта «теплеет» после отметки, заметки работают.

## До старта
Фазы 3–4 закрыты.

## Объём
- [ ] 5a: экран контакта — статус, история, заметки, редактирование/удаление
- [ ] 5b: «я связался» → `LogInteractionUseCase` (канал + комментарий), обновляет `lastInteraction`
- [ ] 5c: CRUD заметок (оживить `AddNoteFragment`/`EditNoteFragment`)
- [ ] 5d: форма добавления — заметки и handle'ы каналов

## Вне объёма
- <!-- уточнить в начале фазы -->

## Затрагиваемые файлы и модули
| Модуль | Что меняется |
|---|---|
| экран контакта (новый) | 5a: карточка по `templates/module.md` |
| `backend/interaction` | 5b: `LogInteractionUseCase` |
| [notes](../modules/notes.md) / `backend/note` | 5c: CRUD заметок |
| [screen-add-contact](../modules/screen-add-contact.md), `backend/channel` | 5d: заметки и каналы в форме |

## Тесты
JUnit для use case'ов, ViewModel экрана контакта

## Критерии готовности (DoD)
- [ ] Команда проверки зелёная
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [ ] Новые решения записаны в DECISIONS.md
- [ ] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 5b. Read docs/phases/phase-5.md (section 5b). /orch-add-feature "I contacted them" interaction logging.
```

## Итоги фазы
<!-- Заполняется в конце фазы. -->
