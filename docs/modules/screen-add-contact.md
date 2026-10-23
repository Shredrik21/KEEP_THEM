# frontend/activity_add_contact

**Пакеты:** `frontend/activity_add_contact/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** фрагмент добавления контакта поверх главного экрана (имя, лимит дней).
**Файлы:** `AddContactFragment`; макет `fragment_add_contact.xml`.
**Зависимости:** actions (`CreateContactAction`, `FragmentBackAction`, `ActionBinder`); контейнеры из `activity_main.xml`.
**Проблемы:** системная «Назад» не возвращает главный экран; настройка `FragmentBackAction` продублирована; тост на английском; блоки «Заметки» и «Связать с» в макете не подключены.
**Планы:** фаза 5d — заметки и каналы в форме.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
