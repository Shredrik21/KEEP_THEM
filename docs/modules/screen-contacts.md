# frontend/activity_contacts

**Пакеты:** `frontend/activity_contacts/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** список контактов, окрашенных по статусу.
**Файлы:** `ContactsActivity`, `ContactAdapter`; макеты `activity_contacts.xml`, `contact_item.xml`.
**Зависимости:** contact/domain, helpers.
**Проблемы:** не собирается — `ContactsActivity.onCreate` использует `R.id.recycler_view_contacts`, в макете `contacts_recycler_view` (скрыто `@SuppressLint`); адаптер не создаётся, данных нет; кнопка «добавить» и счётчики не обработаны; адаптер без обновления данных и падает на null-списке; `status_indicator_contacts_activity.xml` не используется.
**Планы:** фаза 0b — сборка; фаза 2 — `ContactsViewModel` + `ListAdapter`.
**Сверено с кодом:** 2026-10-23, фаза 0a (до чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
