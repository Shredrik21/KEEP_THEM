# Постановка: фаза 1 — корректный слой данных и первые тесты

**Где работать:** ПК разработчика, папка `C:\Users\asusV\ClaudeBase\ClaudeProjects\ShredrikWorkspace\KEEP_THEM`.
**Перед стартом:** изменения фазы 0b закоммичены разработчиком, `git status` чистый.
**Команда:** `/orch-fix-defect` (если недоступна — вручную по «Объёму» и DoD, сообщить разработчику).

## Цель
Репозиторий не роняет UI, ключевые правила домена покрыты JUnit-тестами.

## Шаги
1. Прочитать `CLAUDE.md`, `docs/STATUS.md`, `docs/phases/phase-1.md`, карточки: repository, actions, contact-domain, contact-data, database.
2. `ContactRepository`: `onResult` у `getAllContacts`/`getContactById` — на main-поток (через существующий `Handler`).
3. `deleteContact`: убрать вложенный `io.execute`.
4. `mapAll`: пустой список вместо null; убрать лишние импорты `Context`, `Executor`.
5. `CreateContactAction`: null-проверка `thresholdDays`; вынести проверку ввода в новый `ContactInputValidator` (пакет actions).
6. JUnit (`app/src/test/`): границы статуса 80/40/0 %, конструктор `Contact`, `ContactInputValidator`, `ContactMapper`, `RoomTypeConverter` (~25 тестов).
7. `./gradlew :app:assembleDebug` и `./gradlew :app:testDebugUnitTest` — зелёные.
8. `/sync-docs`: карточки 5 модулей, строки MODULES.md (колонка «Тесты»), ADR в DECISIONS.md, если был выбор (например, где живёт валидатор).
9. STATUS.md: фаза 1 ✅, запись в журнале; заполнить «Итоги фазы» в phase-1.md.

## Вне объёма
LiveData/ViewModel (фаза 2), миграции и `fallbackToDestructiveMigration` (фаза 3), правки UI и навигации, новые библиотеки (кроме JUnit, если его нет).

## Критерии готовности (DoD)
- [ ] assembleDebug и testDebugUnitTest зелёные, ~25 тестов
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки модулей и MODULES.md сверены (`/sync-docs`)
- [ ] Новые решения — в DECISIONS.md
- [ ] Claude не коммитит: в конце показать `git diff --stat` и список изменённых docs

## Отчёт в конце
Список изменённых файлов, число тестов и результат команд, что не сделано и почему.
