# Фаза 1 — Корректный слой данных и первые тесты

**Статус:** ✅ · **Размер:** S · **Команда:** `/orch-fix-defect` · **Начата:** 2026-10-23 · **Закрыта:** 2026-10-23

## Цель
Репозиторий не роняет UI, ключевые правила домена покрыты тестами.

## До старта
Фаза 0 закрыта.

## Объём
- [x] `ContactRepository`: результаты чтения → main-поток
- [x] убрать вложенный `io.execute` в `deleteContact`
- [x] исправить null-проверку в `mapAll`
- [x] null-проверка `thresholdDays` в `CreateContactAction`, вынести `ContactInputValidator`
- [x] JUnit: границы статуса 80/40/0 %, конструктор `Contact`, валидатор, `ContactMapper`, `RoomTypeConverter`

## Вне объёма
- LiveData/ViewModel (фаза 2), миграции (фаза 3), UI и навигация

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
- [x] Команда проверки зелёная
- [x] STATUS.md: фаза ✅, запись в журнале
- [x] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [x] Новые решения записаны в DECISIONS.md
- [x] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 1. Read docs/phases/phase-1.md. /orch-fix-defect repository threading bugs, then add JUnit coverage for domain status rules and validation.
```

## Итоги фазы
- `assembleDebug`, `testDebugUnitTest` зелёные: 38 тестов (`ContactTest` 13, `ContactInputValidatorTest` 11, `ContactRepositoryTest` 5, `ContactMapperTest` 4, `RoomTypeConverterTest` 4). Тесты репозитория до фикса воспроизводили все три бага.
- ADR-9: main-поток передаётся в `ContactRepository` как `Executor` (тестируемо без Robolectric), поэтому импорт `Executor` остался.
- Долг: ветка «невалидный UUID» в `RoomTypeConverter` не покрыта (зовёт `android.util.Log`), закрыть при переходе на Robolectric или обёртку логгера.
- Хук-форматтер переводит Java в 2 пробела; поток вернул 4. Проверить настройку хука.
- Коммиты подготовлены разработчику: fix / refactor / test / docs.
