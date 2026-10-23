# Фаза 0 — Зелёная сборка и гигиена

**Статус:** 🟡 (0a) · **Размер:** S · **Команда:** `/orch-fix-defect` · **Начата:** — · **Закрыта:** —

## Цель
Проект собирается, есть система контекста для работы по фазам.

## До старта
0b: разработчик разобрал и закоммитил незакоммиченный рефакторинг (часть файлов переписать/удалить).

## Объём
- [x] 0a: корневой `CLAUDE.md` (манифест, правило «Claude не коммитит», импорт `@docs/STATUS.md`)
- [x] 0a: каркас `docs/` — сделан 2026-10-23
- [x] 0a: карточки модулей `docs/modules/*.md` — сделаны 2026-10-23
- [x] 0a: правки по ревью спецификации (ADR-8, правило обновления docs) — 2026-10-23
- [ ] 0b: после чистки рефакторинга заново сверить карточки модулей с кодом
- [ ] 0b: исправить `R.id.recycler_view_contacts` → `contacts_recycler_view` (`ContactsActivity.onCreate`)
- [ ] 0b: убрать дубль material 1.9.0, объявить `androidx.cardview` в `libs.versions.toml`
- [ ] 0b: вернуть https `distributionUrl` в `gradle-wrapper.properties`

## Вне объёма
- <!-- уточнить в начале фазы -->

## Затрагиваемые файлы и модули
| Модуль | Что меняется |
|---|---|
| `docs/`, корневой `CLAUDE.md` | 0a: система контекста |
| [screen-contacts](../modules/screen-contacts.md) | 0b: id `RecyclerView` в `ContactsActivity.onCreate` |
| [LIBRARIES.md](../LIBRARIES.md) | 0b: `libs.versions.toml`, `gradle-wrapper.properties` |

## Тесты
`./gradlew :app:assembleDebug`

В 0b роль падающего теста для `/orch-fix-defect` играет упавший `assembleDebug`: он красный до исправления и должен стать зелёным после.

## Критерии готовности (DoD)
- [ ] Команда проверки зелёная
- [ ] STATUS.md: фаза ✅, запись в журнале
- [ ] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [ ] Новые решения записаны в DECISIONS.md
- [ ] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 0b. Read docs/phases/phase-0.md. /orch-fix-defect fix the build break and the Gradle hygiene items from the phase card. Do not commit.
```

## Итоги фазы
<!-- Заполняется в конце фазы. -->
