# Фаза 0 — Зелёная сборка и гигиена

**Статус:** ✅ · **Размер:** S · **Команда:** `/orch-fix-defect` · **Начата:** 2026-10-23 · **Закрыта:** 2026-10-23

## Цель
Проект собирается, есть система контекста для работы по фазам.

## До старта
0b: разработчик разобрал и закоммитил незакоммиченный рефакторинг (часть файлов переписать/удалить).

## Объём
- [x] 0a: корневой `CLAUDE.md` (манифест, правило «Claude не коммитит», импорт `@docs/STATUS.md`)
- [x] 0a: каркас `docs/` — сделан 2026-10-23
- [x] 0a: карточки модулей `docs/modules/*.md` — сделаны 2026-10-23
- [x] 0a: правки по ревью спецификации (ADR-8, правило обновления docs) — 2026-10-23
- [x] 0b: после чистки рефакторинга заново сверить карточки модулей с кодом
- [x] 0b: исправить `R.id.recycler_view_contacts` → `contacts_recycler_view` (`ContactsActivity.onCreate`)
- [x] 0b: убрать дубль material 1.9.0, объявить `androidx.cardview` в `libs.versions.toml`
- [x] 0b: вернуть https `distributionUrl` в `gradle-wrapper.properties`

## Вне объёма
- Остальные проблемы карточек (потоки репозитория, destructive migration, тесты) — фазы 1–3.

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
- [x] Команда проверки зелёная
- [x] STATUS.md: фаза ✅, запись в журнале
- [x] Карточки затронутых модулей (`docs/modules/*.md`) сверены с кодом, строки в MODULES.md актуальны (`/sync-docs`)
- [x] Новые решения записаны в DECISIONS.md
- [x] Изменения ждут коммита разработчика (Claude не коммитит)

## Стартовый промпт
```
Phase 0b. Read docs/phases/phase-0.md. /orch-fix-defect fix the build break and the Gradle hygiene items from the phase card. Do not commit.
```

## Итоги фазы
- `./gradlew :app:assembleDebug :app:testDebugUnitTest` зелёные (2026-10-23).
- `ContactsActivity.onCreate`: `R.id.contacts_recycler_view`.
- `app/build.gradle`: убран `material:1.9.0`, добавлен `libs.cardview` (1.0.0 в `libs.versions.toml`).
- `gradle-wrapper.properties`: https `distributionUrl` и `networkTimeout=60000` — с умолчанием 10 с wrapper не успевал скачать дистрибутив.
- Все 12 карточек сверены с кодом после чистки; `screen-contacts` ⛔ → 🟡.
- Новых ADR нет: правки следуют карточке фазы.
