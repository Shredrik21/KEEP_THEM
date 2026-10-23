# Phase 4 — Swipe navigation

**Status:** ⬜ · **Size:** M · **Command:** `/orch-refine-code` · **Started:** — · **Closed:** —

## Goal
Back works everywhere; one `MainActivity`; main screens switch by swipe, no bottom navigation.

## Before start
ADR-7 accepted in a changed form (swipes, no BottomNavigation). Phases 2–3 closed. At planning: decide whether Navigation component is used for non-swipe destinations.

## Scope
- [ ] one `MainActivity` hosting fragments; swipe between main screens (e.g. `ViewPager2`), no BottomNavigation
- [ ] Contacts / Statistics / Settings → Fragment; AddContact opens on top (not a swipe page)
- [ ] delete `ActionBinder`, `OpenActivityAction`, `OpenFragmentAction`, `FragmentBackAction`
- [ ] close the back-press TODO in `MainActivity`

## Out of scope
- <!-- clarify at the start of the phase -->

## Affected files and modules
| Module | What changes |
|---|---|
| [screen-main](../modules/screen-main.md) | the only `MainActivity`, swipe host |
| [screen-contacts](../modules/screen-contacts.md), [screens-stub](../modules/screens-stub.md) | Activity → Fragment |
| [screen-add-contact](../modules/screen-add-contact.md) | destination instead of manual showing |
| [actions](../modules/actions.md) | navigation actions deleted |
| [ARCHITECTURE.md](../ARCHITECTURE.md) | navigation "Target" → "Now" |

## Tests
Espresso test of swipes and Back on the phone

## Definition of Done (DoD)
- [ ] Check command is green
- [ ] STATUS.md: phase ✅, journal entry (Librarian)
- [ ] Cards of affected modules (`docs/modules/*.md`) checked against code, rows in MODULES.md current (`/sync-docs`)
- [ ] New decisions recorded in DECISIONS.md
- [ ] UI decisions recorded in `docs/design/ui-registry.md`
- [ ] Changes wait for the developer's commit (Claude does not commit)

## Start prompt
```
Phase 4. Read docs/phases/phase-4.md. /orch-refine-code migrate to a single MainActivity with swipe navigation between fragments, no bottom navigation (ADR-7).
```

## Phase results
<!-- Filled in at the end of the phase. -->
