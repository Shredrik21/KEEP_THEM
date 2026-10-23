# actions

**Пакеты:** `actions/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** действия по клику и создание контакта.
**Файлы:** `Action`, `ActionBinder` (вешает `Action` на клик), `contact/CreateContactAction` (сохранение), `contact/ContactInputValidator` (проверка ввода формы по `ContactRules`, чистая Java), `navigation/OpenActivityAction`, `OpenFragmentAction`, `FragmentBackAction`.
**Зависимости:** KEEP_THEM_APP, repository, contact/domain; androidx.fragment, appcompat.
**Тесты:** `ContactInputValidatorTest` (11): null/пустые поля, границы длины имени и лимита дней, нечисловой ввод.
**Проблемы:** `CreateContactAction` не реализует `Action` (свой `Listener`) и не покрыт тестами (зовёт статический `KEEP_THEM_APP`); сообщения смешаны EN/RU и не в `strings.xml`.
**Планы:** фаза 2 — use cases; фаза 4 — навигационные действия удаляются (Navigation component).
**Сверено с кодом:** 2026-10-23, фаза 1. Статус — в [MODULES.md](../MODULES.md).
