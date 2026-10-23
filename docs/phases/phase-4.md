# Фаза 4 — Navigation component

**Статус:** ⬜ · **Размер:** M · **Команда:** `/orch-refine-code` · **Начата:** — · **Закрыта:** —

## Цель
«Назад» и Up работают везде, одна Activity.

## До старта
Подтверждено ADR-7. Фазы 2–3 закрыты.

## Объём
- [ ] одна `MainActivity` + `nav_graph.xml`
- [ ] Contacts / Statistics / Settings → Fragment, AddContact — destination
- [ ] удалить `ActionBinder`, `OpenActivityAction`, `OpenFragmentAction`, `FragmentBackAction`
- [ ] закрыть TODO про back press в `MainActivity`

## Вне объёма
- <!-- уточнить в начале фазы -->

## Затрагиваемые файлы и модули
| Модуль | Что меняется |
|---|---|
| [screen-main](../modules/screen-main.md) | единственная `MainActivity` + `nav_graph.xml` |
| [screen-contacts](../modules/screen-contacts.md), [screens-stub](../modules/screens-stub.md) | Activity → Fragment |
| [screen-add-contact](../modules/screen-add-contact.md) | destination вместо ручного показа |
| [actions](../modules/actions.md) | навигационные действия удаляются |
| [ARCHITECTURE.md](../ARCHITECTURE.md) | навигация «Цель» → «Сейчас» |

## Тесты
Espresso-тест переходов на телефоне

## Критерии готовности (DoD)
- [ ] Команда проверки зелёная
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [ ] Новые решения записаны в DECISIONS.md
- [ ] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 4. Read docs/phases/phase-4.md. /orch-refine-code migrate to single-activity Navigation.
```

## Итоги фазы
<!-- Заполняется в конце фазы. -->
