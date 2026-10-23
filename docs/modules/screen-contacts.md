# frontend/activity_contacts

**Пакеты:** `frontend/activity_contacts/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** список контактов, окрашенных по статусу.
**Файлы:** `ContactsActivity`, `ContactAdapter`; макеты `activity_contacts.xml`, `contact_item.xml`.
**Зависимости:** contact/domain, helpers.
**Проблемы:** `@SuppressLint("MissingInflatedId")` в `ContactsActivity.onCreate` больше не нужен (id исправлен в 0b), но скрывает будущие ошибки id; адаптер не создаётся, данных нет; кнопка «добавить» и счётчики не обработаны; адаптер без обновления данных и падает на null-списке; `status_indicator_contacts_activity.xml` не используется.
**Планы:** фаза 2 — `ContactsViewModel` + `ListAdapter`.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
