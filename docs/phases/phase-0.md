# Phase 0 — Green build and hygiene

**Status:** ✅ · **Size:** S · **Command:** `/orch-fix-defect` · **Started:** 2026-10-23 · **Closed:** 2026-10-23

## Goal
The project builds; there is a context system for working in phases.

## Before start
0b: the developer sorted out and committed the uncommitted refactoring (some files rewritten/deleted).

## Scope
- [x] 0a: root `CLAUDE.md` (manifest, "Claude does not commit" rule, imports `@docs/STATUS.md`)
- [x] 0a: `docs/` skeleton — done 2026-10-23
- [x] 0a: module cards `docs/modules/*.md` — done 2026-10-23
- [x] 0a: spec review fixes (ADR-8, docs update rule) — 2026-10-23
- [x] 0b: after the refactoring cleanup, re-check module cards against code
- [x] 0b: fix `R.id.recycler_view_contacts` → `contacts_recycler_view` (`ContactsActivity.onCreate`)
- [x] 0b: remove duplicate material 1.9.0, declare `androidx.cardview` in `libs.versions.toml`
- [x] 0b: restore https `distributionUrl` in `gradle-wrapper.properties`

## Out of scope
- Other card problems (repository threading, destructive migration, tests) — phases 1–3.

## Affected files and modules
| Module | What changes |
|---|---|
| `docs/`, root `CLAUDE.md` | 0a: context system |
| [screen-contacts](../modules/screen-contacts.md) | 0b: `RecyclerView` id in `ContactsActivity.onCreate` |
| [LIBRARIES.md](../LIBRARIES.md) | 0b: `libs.versions.toml`, `gradle-wrapper.properties` |

## Tests
`./gradlew :app:assembleDebug`

In 0b the failing `assembleDebug` plays the failing test for `/orch-fix-defect`: red before the fix, green after.

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 0b. Read docs/phases/phase-0.md. /orch-fix-defect fix the build break and the Gradle hygiene items from the phase card. Do not commit.
```

## Phase results
- `./gradlew :app:assembleDebug :app:testDebugUnitTest` green (2026-10-23).
- `ContactsActivity.onCreate`: `R.id.contacts_recycler_view`.
- `app/build.gradle`: removed `material:1.9.0`, added `libs.cardview` (1.0.0 in `libs.versions.toml`).
- `gradle-wrapper.properties`: https `distributionUrl` and `networkTimeout=60000` — with the default 10 s the wrapper could not download the distribution.
- All 12 cards checked against code after the cleanup; `screen-contacts` ⛔ → 🟡.
- No new ADRs: the changes follow the phase card.
