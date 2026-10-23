# backend/repository

**Пакеты:** `backend/repository/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** асинхронный доступ к контактам: DAO на однопоточном executor, результат через колбэки.
**Файлы:** `ContactRepository` (`CallbackRead<R>`, `CallbackWrite`).
**Зависимости:** contact/data, contact/domain; Android `Handler` (через `Executor main`).
**Как работает:** DAO вызывается на `io`, все колбэки (`onResult`, `onSuccess`, `onError`) идут через `Executor main` — в приложении это `Handler(mainLooper)::post`. Package-private конструктор с `Executor main` нужен для JVM-тестов (ADR-9). `getAllContacts` при null от DAO отдаёт пустой список.
**Используется:** только `insertContact` (из `CreateContactAction`).
**Тесты:** `ContactRepositoryTest` (5): колбэки чтения через main, пустой список, null для неизвестного id, одна IO-задача в `deleteContact`.
**Проблемы:** нет известных; чтение без `LiveData`, UI сам подписывается на колбэки.
**Планы:** фаза 2 — чтение через `LiveData`.
**Сверено с кодом:** 2026-10-23, фаза 1. Статус — в [MODULES.md](../MODULES.md).
