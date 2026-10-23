# frontend/activity_main

**Пакеты:** `frontend/activity_main/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** главный экран: логотип, 4 счётчика статусов, приветствие, кнопки «Контакты», «Добавить контакт», «Статистика», «Настройки».
**Файлы:** `MainActivity`, `StatusCircleHelper`, `WelcomeMessageHelper`; макет `activity_main.xml`.
**Зависимости:** actions, helpers, AddContactFragment, все Activity.
**Проблемы:** счётчики захардкожены 15/16/13/1; приветствие статичное; TODO про `MainViewModel` и «Назад»; цвета WARM/CHILLY не совпадают с `ConnectionStatusColorHelper`; `WelcomeMessageHelper` без null-проверки.
**Планы:** фаза 2 — счётчики из БД; фаза 9 — динамические приветствия.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
