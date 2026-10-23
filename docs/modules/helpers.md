# frontend/helpers

**Пакеты:** `frontend/helpers/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** общие UI-утилиты.
**Файлы:** `ConnectionStatusColorHelper` (статус → цвет, используется в `ContactAdapter`), `GradientTextHelper` (градиент на тексте логотипа и кнопок).
**Зависимости:** contact/domain.
**Проблемы:** NPE при null-статусе; цвета расходятся с `MainActivity`; режимы RADIAL/SWEEP не проверены; при нулевом размере view градиент молча не применяется; закомментированный старый метод.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
