# Реестр модулей

> Сводка: что делает модуль, от чего зависит, насколько готов. **Статус модуля хранится только здесь**, карточки его не повторяют. Детали — в `modules/<модуль>.md`.
> Корень пакета: `app/src/main/java/com/example/keepthem/`. Сверено с кодом 2026-10-23 (31 файл, включая незакоммиченный рефакторинг; после чистки в 0b сверить заново). Легенда: ⬜ заглушка · 🟡 частично · ✅ работает и покрыт тестами · ⛔ сломан · ⏸ отключён (полностью — в корневом `CLAUDE.md`).

| Модуль (пакет) | Назначение | Зависит от | Статус | Тесты | След. фаза | Детали |
|---|---|---|---|---|---|---|
| `backend/contact/domain` | Модель `Contact`, расчёт `ConnectionStatus`, `ContactRules` | — | 🟡 образец | нет | 1 | [contact-domain](modules/contact-domain.md) |
| `backend/contact/data` | Room: `ContactEntity`, `ContactDao`, `ContactMapper` | domain | 🟡 | нет | 1 | [contact-data](modules/contact-data.md) |
| `backend/repository` | `ContactRepository`, асинхронный доступ | data, domain | 🟡 баги потоков | нет | 1 | [repository](modules/repository.md) |
| `backend/database` | Room-база v2, конвертеры | data | 🟡 destructive migration | нет | 1 | [database](modules/database.md) |
| `backend` (`KEEP_THEM_APP`) | Application, статические геттеры БД/репозитория | database, repository | 🟡 | нет | 2 | [app](modules/app.md) |
| `actions` | Клик → действие, создание контакта, навигация | app, repository, domain | 🟡 будет заменён | нет | 1 | [actions](modules/actions.md) |
| `frontend/activity_main` | Главный экран | actions, helpers, все экраны | 🟡 счётчики-заглушки | нет | 2 | [screen-main](modules/screen-main.md) |
| `frontend/activity_add_contact` | Форма добавления контакта | actions | 🟡 сохраняет в Room | нет | 4 | [screen-add-contact](modules/screen-add-contact.md) |
| `frontend/activity_contacts` | Список контактов | domain, helpers | ⛔ не собирается | нет | 0b | [screen-contacts](modules/screen-contacts.md) |
| `backend/entities` + `frontend/notes` | Заметки | — | ⏸ отключено | нет | 3 | [notes](modules/notes.md) |
| `frontend/activity_statistics`, `activity_settings` | Статистика, настройки | — | ⬜ пустые | нет | 4 | [screens-stub](modules/screens-stub.md) |
| `frontend/helpers` | Цвет статуса, градиент текста | domain | 🟡 | нет | — | [helpers](modules/helpers.md) |

«След. фаза» — ближайшая фаза, которая меняет модуль; полный план — в карточке. Граф зависимостей — в [ARCHITECTURE.md](ARCHITECTURE.md#граф-модулей). Библиотеки — в [LIBRARIES.md](LIBRARIES.md).

## Планируемые модули

| Модуль | Назначение | Фаза |
|---|---|---|
| `di` / `AppContainer` | ручной DI вместо статики | 2 |
| `backend/interaction` | история общения, `LogInteractionUseCase` | 3, 5 |
| `backend/note` | заметки с `contact_id` | 3 |
| `backend/channel` | `ContactChannel` (тип + handle) | 3, 7 |
| экран контакта | статус, история, заметки | 5 |
| `reminders` | WorkManager, уведомления | 6 |
| `:telegram` | TDLib за `MessengerActivitySource` | 8 |

## Удалённые

| Модуль | Когда | Фаза | Куда ушла логика |
|---|---|---|---|
| — | | | |

## Правила ведения

- Модуль = фича или слой, а не обязательно один пакет. ViewModel экрана описывается в карточке этого экрана (отдельной строки нет).
- Строка и карточка обновляются сразу после правки кода модуля, не в конце фазы.
- Статус ✅ только при колонке «Тесты» ≠ «нет».
- Новый модуль = строка здесь + карточка по [templates/module.md](templates/module.md). Существующие карточки приводятся к шаблону при первой правке модуля.
- Переехал пакет (например, экраны → фрагменты в фазе 4) — меняется строка «Пакеты:» в карточке; имя карточки остаётся.
- Удалённый модуль переносится в «Удалённые» с датой и фазой; карточка остаётся с пометкой «удалён».
