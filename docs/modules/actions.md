# actions

**Пакеты:** `actions/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** действия по клику и создание контакта.
**Файлы:** `Action`, `ActionBinder` (вешает `Action` на клик), `contact/CreateContactAction` (валидация + сохранение), `navigation/OpenActivityAction`, `OpenFragmentAction`, `FragmentBackAction`.
**Зависимости:** KEEP_THEM_APP, repository, contact/domain; androidx.fragment, appcompat.
**Проблемы:** `CreateContactAction` не реализует `Action` (свой `Listener`); при `thresholdDays == null` NPE; сообщения смешаны EN/RU и не в `strings.xml`.
**Планы:** фаза 2 — use cases; фаза 4 — навигационные действия удаляются (Navigation component).
**Сверено с кодом:** 2026-10-23, чистка рефакторинга (убраны лишние импорты `CreateContactAction`). Статус — в [MODULES.md](../MODULES.md).
