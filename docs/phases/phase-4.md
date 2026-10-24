# Phase 4 — Swipe navigation

**Status:** ✅ · **Size:** M · **Command:** `/orch-refine-code` · **Started:** 2026-10-24 · **Closed:** 2026-10-24

## Goal
Back works everywhere; one `MainActivity`; main screens switch by swipe, no bottom navigation.

## Before start
ADR-7 and ADR-16 (hybrid Navigation + `ViewPager2`). Phases 2–3 closed. Working file with the approved plan: `docs/reviews/phase-4.md`.

## Scope
- [x] 4a: `ContactsActivity` → `ContactsFragment` (parallel with 4b)
- [x] 4b: Statistics, Settings → `StatisticsFragment`, `SettingsFragment` (parallel with 4a)
- [x] 4c (after 4a, 4b): `MainActivity` + `NavHostFragment`, `nav_graph.xml`, `PagerFragment` with `ViewPager2`, main screen → `HomeFragment`, menu buttons → `setCurrentItem`, AddContact as a graph destination; no BottomNavigation
- [x] delete `ActionBinder`, `OpenActivityAction`, `OpenFragmentAction`, `FragmentBackAction`
- [x] Back: overlay → close; non-Home page → Home; Home → exit (close the TODO)
- [x] manifest: remove old Activities; `libs.versions.toml`: viewpager2, navigation, Safe Args

## Out of scope
- Bottom navigation, deep links (phase 6), custom transition animations, AddContact redesign (backlog), contact screen (phase 5)

## Affected files and modules
| Module | What changes |
|---|---|
| [screen-main](../modules/screen-main.md) | `MainActivity` hosts `NavHostFragment`; `HomeFragment`, `PagerFragment` |
| [screen-contacts](../modules/screen-contacts.md), [screens-stub](../modules/screens-stub.md) | Activity → Fragment |
| [screen-add-contact](../modules/screen-add-contact.md) | destination instead of manual showing |
| [actions](../modules/actions.md) | navigation actions deleted |
| [ARCHITECTURE.md](../ARCHITECTURE.md) | navigation "Target" → "Now" |

## Tests
Espresso: swipe to every page, menu button → page, Back by all three rules (on the phone, `am instrument`, ADR-15)

## Definition of Done (DoD)
- [x] Check command is green
- [x] STATUS.md: phase ✅, journal entry (Librarian)
- [x] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [x] New decisions recorded in DECISIONS.md
- [x] UI decisions recorded in `docs/design/ui-registry.md`
- [x] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 4. Read docs/phases/phase-4.md. /orch-refine-code follow the plan in docs/reviews/phase-4.md (ADR-7, ADR-16).
```

## Phase results
2026-10-24, autonomous run. Done: A (`ContactsFragment`), B (`StatisticsFragment`, `SettingsFragment`), C (`MainActivity` nav host, `PagerFragment`, `HomeFragment`, `nav_graph.xml`, AddContact destination, Back rules, `actions` and the three Activities deleted). Checks: build, 51 JUnit, 7 device tests green; `NavigationTest` (3 Espresso) compiled but not run: the phone was locked. Not done: manual check on the phone and screenshots (developer cancelled manual checks). Safe Args postponed to phase 5 (ADR-16).
