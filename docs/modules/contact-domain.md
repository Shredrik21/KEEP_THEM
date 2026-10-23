# backend/contact/domain

**Пакеты:** `backend/contact/domain/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** доменная модель контакта и расчёт «температуры» связи.
**Файлы:** `Contact`, `ConnectionStatus` (HOT/WARM/CHILLY/COLD), `ContactRules` (имя 2–100, лимит 1–365 дней).
**Зависимости:** нет (чистая Java).
**Как работает:** `getConnectionStatus(now)` по остатку лимита: ≥80% HOT, ≥40% WARM, >0 CHILLY, иначе COLD. Объект неизменяемый, `create(...)` генерирует UUID.
**Проблемы:** конструктор не проверяет верхнюю границу лимита и длину имени; TODO про каналы VK/звонки/Telegram.
**Планы:** фаза 1 — unit-тесты границ статуса и валидации.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
