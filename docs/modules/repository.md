# backend/repository

**Пакеты:** `backend/repository/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** асинхронный доступ к контактам: DAO на однопоточном executor, результат через колбэки.
**Файлы:** `ContactRepository` (`CallbackRead<R>`, `CallbackWrite`).
**Зависимости:** contact/data, contact/domain; Android `Handler`.
**Используется:** только `insertContact` (из `CreateContactAction`).
**Проблемы:** `getAllContacts`/`getContactById` зовут `onResult` на фоновом потоке, ошибки — на главном; `deleteContact` дважды ставит задачу; `mapAll` возвращает null вместо пустого списка; лишние импорты `Context`, `Executor`.
**Планы:** фаза 1 — починить потоки; фаза 2 — чтение через `LiveData`.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
