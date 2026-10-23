# Phase 2.5 — List UI cleanup

**Status:** ✅ · **Size:** S · **Command:** `/orch-refine-code` · **Started:** 2026-10-23 · **Closed:** 2026-10-23

## Goal
The list row shows status as an accent; dead UI resources removed.

## Scope
- [x] `ContactAdapter`: no solid row fill; status accent coloured by `ConnectionStatusColorHelper.of`
- [x] delete Codystar font and the commented-out old gradient in `GradientTextHelper`
- [x] `AddContactFragment` toast → `strings.xml` (Russian)
- [x] UI decisions in `docs/design/ui-registry.md`

## Out of scope
- AddContact redesign (BottomSheet + blur) — backlog in STATUS; animations, transitions, logo gradient.

## Affected modules
[screen-contacts](../modules/screen-contacts.md), [helpers](../modules/helpers.md), [screen-add-contact](../modules/screen-add-contact.md)

## Phase results
- `contact_item.xml`: `View` `contact_status_accent` 4dp wide on the left, full row height; `ContactAdapter.ContactViewHolder.bind` paints only it. Row has no fill, name stays `primary_text`.
- Codystar removed (`res/font/codystar_light.xml`, `preloaded_fonts.xml`); old logo gradient removed.
- Toast: `R.string.contact_created_message` = «Контакт добавлен».
- `assembleDebug`, `testDebugUnitTest` green: 51 tests. Checked on the phone by the developer.
- Deviation: the 4dp stripe was chosen from `tokens.md` without asking the Designer first; the Designer may change it.
- Open: something appends `/docs/reviews` lines to `.gitignore`; source not found in `.claude/` or `.git/hooks`.
- Working file (outside git): `docs/reviews/phase-2.5.md`.
