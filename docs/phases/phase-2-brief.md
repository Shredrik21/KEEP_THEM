# Постановка: фаза 2 — фундамент MVVM и DI

**Где работать:** ПК разработчика, папка `KEEP_THEM`.
**Перед стартом:** фаза 1 закоммичена разработчиком, `git status` чистый, 38 тестов зелёные.
**Команда:** `/orch-refine-code` (если недоступна — вручную по шагам и DoD, сообщить разработчику).

## Цель
Главный экран и список контактов работают на реальных данных из Room через ViewModel.

## Шаги
1. Прочитать `CLAUDE.md`, `docs/phases/phase-2.md`, `docs/ARCHITECTURE.md`, ADR-9 в `DECISIONS.md`, карточки: app, contact-data, repository, screen-main, screen-contacts, actions.
2. `AppContainer` (новый пакет `di`): создаёт БД, `ContactRepository`, действия; static-поля `KEEP_THEM_APP` убрать. Карточка `docs/modules/di.md` по шаблону + строка в MODULES.md.
3. `ContactDao.observeAll(): LiveData<List<ContactEntity>>`, `ContactRepository.observeAll(): LiveData<List<Contact>>` (маппинг через `Transformations.map`).
4. Тесты сначала: `MainViewModelTest`, `ContactsViewModelTest` с `InstantTaskExecutorRule` и фиксированным `now`.
5. `MainViewModel`: счётчики по `ConnectionStatus` вместо захардкоженных 15/16/13/1.
6. `ContactsViewModel` + `ContactAdapter` на `ListAdapter`/`DiffUtil`.
7. `actions`: решить, остаются ли действия или становятся use case'ами; выбор — ADR-10.
8. `assembleDebug` и `testDebugUnitTest` зелёные; ручная проверка на телефоне через adb: добавить контакт → счётчики и список обновились.
9. `/sync-docs`: карточки, MODULES.md, DATA_MODEL.md (новый метод Dao), LIBRARIES.md (lifecycle, arch-core-testing), ARCHITECTURE.md (DI). STATUS и «Итоги фазы» не трогать — их ведёт поток плана.

## Вне объёма
Hilt/Dagger (ручной DI), Navigation component (фаза 4), схема v3 и миграции (фаза 3), новые экраны, редизайн UI.

## Критерии готовности (DoD)
- [ ] Сборка и тесты зелёные, есть ViewModel-тесты
- [ ] Счётчики и список на данных из БД, проверено на телефоне
- [ ] Карточки, MODULES.md, DATA_MODEL, LIBRARIES, ARCHITECTURE сверены (`/sync-docs`)
- [ ] ADR-10 (actions vs use case) и другие решения — в DECISIONS.md
- [ ] Claude не коммитит: в конце `git diff --stat`, предложенные сообщения коммитов

## Отчёт в конце
Изменённые файлы, число тестов и результат команд, результат проверки на телефоне, отступления и долг.

## Передача Резюмеру
1. В конце фазы записать полный diff фазы в `docs\reviews\phase-2.diff` (`git diff` от последнего коммита фазы 1, включая новые файлы: `git add -N .` перед diff).
2. Сообщить потоку «Резюмер изменений»: путь к diff, ссылку на свой поток, краткий отчёт.
3. Мелкий фидбек разработчика придёт от Резюмера в этот поток: вносить правки здесь же, обновлять diff и сообщать Резюмеру. Крупные изменения объёма — через Планировщика.
