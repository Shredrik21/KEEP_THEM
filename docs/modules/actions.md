# [deleted 2026-10-24, phase 4] actions — navigation actions on click

**Packages:** `app/src/main/java/com/example/keepthem/actions/`
**Purpose:** attaches navigation actions to buttons. Contact creation moved to `usecase` (ADR-10).
**Files:** `Action`, `ActionBinder` (binds an `Action` to a click), `navigation/OpenActivityAction`, `OpenFragmentAction`, `FragmentBackAction`.
**Public API:** `ActionBinder.bind(View, Action)`; `Action.execute(Context)`.
**Depends on:** androidx.fragment, appcompat.
**Used by:** `MainActivity`, `AddContactFragment`.
**Invariants:** —
**Tests:** none (navigation through Android API only).
**Paints UI:** `OpenFragmentAction.execute`, `FragmentBackAction.execute` switch screens with `setVisibility(GONE/VISIBLE)`, no transitions or animations. See [ui-audit](../design/ui-audit.md).
**Problems:** navigation by hand via container ids, system Back does not work.
**Plans:** deleted in phase 4: navigation is `nav_graph.xml` + `PagerFragment` (ADR-16), click listeners are set directly in fragments.
**Verified against code:** 2026-10-24, phase 4 (package removed)
