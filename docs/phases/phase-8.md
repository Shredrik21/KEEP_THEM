# Фаза 8 — Telegram через TDLib

**Статус:** ⬜ · **Размер:** XL · **Команда:** `/orch-add-feature ×3` · **Начата:** — · **Закрыта:** —

## Цель
После переписки в Telegram статус контакта меняется сам.

## До старта
Ответ разработчика: какие функции TDLib нужны; готовность `tdlib-jna-android` (HightLights.txt п. 2).

## Объём
- [ ] 8a: Gradle-модуль `:telegram` за `MessengerActivitySource`, сборка обёртки, `api_id`/`api_hash` в `local.properties`
- [ ] 8b: вход телефон → код → 2FA, состояние авторизации
- [ ] 8c: `TelegramActivitySource` читает дату последнего сообщения → `LogInteractionUseCase`

## Вне объёма
- <!-- уточнить в начале фазы -->

## Затрагиваемые файлы и модули
| Модуль | Что меняется |
|---|---|
| `:telegram` (новый Gradle-модуль) | карточка `modules/telegram.md` по `templates/module.md` |
| `backend/interaction` | приём событий от `MessengerActivitySource` |
| [LIBRARIES.md](../LIBRARIES.md), [DECISIONS.md](../DECISIONS.md) | TDLib-обёртка, ADR-3 |

## Тесты
Юнит-тесты с фейком адаптера; ручной прогон входа на телефоне

## Критерии готовности (DoD)
- [ ] Команда проверки зелёная
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [ ] Новые решения записаны в DECISIONS.md
- [ ] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 8a. Read docs/phases/phase-8.md; create docs/modules/telegram.md from docs/templates/module.md. /orch-add-feature :telegram module skeleton behind MessengerActivitySource; app must build without it.
```

## Итоги фазы
<!-- Заполняется в конце фазы. -->
