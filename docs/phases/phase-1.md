# Фаза 1 — Корректный слой данных и первые тесты

**Статус:** ⬜ · **Размер:** S · **Команда:** `/orch-fix-defect` · **Начата:** — · **Закрыта:** —

## Цель
Репозиторий не роняет UI, ключевые правила домена покрыты тестами.

## До старта
Фаза 0 закрыта.

## Объём
- [ ] `ContactRepository`: результаты чтения → main-поток
- [ ] убрать вложенный `io.execute` в `deleteContact`
- [ ] исправить null-проверку в `mapAll`
- [ ] null-проверка `thresholdDays` в `CreateContactAction`, вынести `ContactInputValidator`
- [ ] JUnit: границы статуса 80/40/0 %, конструктор `Contact`, валидатор, `ContactMapper`, `RoomTypeConverter`

## Вне объёма
- <!-- уточнить в начале фазы -->

## Затрагиваемые файлы и модули
| Модуль | Что меняется |
|---|---|
| [repository](../modules/repository.md) | колбэки на main-поток, `deleteContact`, `mapAll` |
| [actions](../modules/actions.md) | `CreateContactAction`, новый `ContactInputValidator` |
| [contact-domain](../modules/contact-domain.md) | тесты статуса и конструктора |
| [contact-data](../modules/contact-data.md) | тесты `ContactMapper` |
| [database](../modules/database.md) | тесты `RoomTypeConverter` |

## Тесты
`./gradlew :app:testDebugUnitTest` (~25 тестов)

## Критерии готовности (DoD)
- [ ] Команда проверки зелёная
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [ ] Новые решения записаны в DECISIONS.md
- [ ] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 1. Read docs/phases/phase-1.md. /orch-fix-defect repository threading bugs, then add JUnit coverage for domain status rules and validation.
```

## Итоги фазы
<!-- Заполняется в конце фазы. -->
