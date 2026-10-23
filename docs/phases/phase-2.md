# Фаза 2 — Фундамент MVVM и DI

**Статус:** ⬜ · **Размер:** M · **Команда:** `/orch-refine-code` · **Начата:** — · **Закрыта:** —

## Цель
Главный экран и список контактов работают на реальных данных.

## До старта
Фаза 1 закрыта (тесты защищают рефакторинг).

## Объём
- [ ] `AppContainer` вместо static-полей в `KEEP_THEM_APP`
- [ ] `ContactDao.observeAll(): LiveData`, `repository.observeAll()`
- [ ] `MainViewModel`: счётчики по `ConnectionStatus` вместо 15/16/13/1
- [ ] `ContactsViewModel` + `ContactAdapter` на ListAdapter/DiffUtil

## Вне объёма
- <!-- уточнить в начале фазы -->

## Затрагиваемые файлы и модули
| Модуль | Что меняется |
|---|---|
| [app](../modules/app.md) | статика → `AppContainer` (новый модуль `di`) |
| [contact-data](../modules/contact-data.md) | `ContactDao.observeAll()` |
| [repository](../modules/repository.md) | `observeAll()` через `LiveData` |
| [screen-main](../modules/screen-main.md) | `MainViewModel`, счётчики из БД |
| [screen-contacts](../modules/screen-contacts.md) | `ContactsViewModel`, `ContactAdapter` на `ListAdapter` |
| [actions](../modules/actions.md) | частично заменяется use case'ами (уточнить в начале фазы) |

## Тесты
ViewModel-тесты через `InstantTaskExecutorRule`, фиксированный `now`

## Критерии готовности (DoD)
- [ ] Команда проверки зелёная
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [ ] Новые решения записаны в DECISIONS.md
- [ ] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 2. Read docs/phases/phase-2.md and docs/ARCHITECTURE.md. /orch-refine-code introduce AppContainer + ViewModels. New ViewModels are new code: write their tests first.
```

## Итоги фазы
<!-- Заполняется в конце фазы. -->
