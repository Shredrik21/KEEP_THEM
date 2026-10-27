# Review bar for Android UI

Shared by every reviewing design-* skill. A finding that does not meet this bar is not reported.

## Evidence, not taste

- Every finding cites `path/to/file:line` (layout XML, style, Kotlin/Java, Composable) **and** what the user sees.
- A visual claim needs a screenshot or a view-hierarchy dump (see [evidence.md](evidence.md)). Without one, the finding is marked **«не проверено визуально» / "not verified visually"** and reasoned from code, never stated as fact.
- A density, radius, palette or voice you merely disagree with is not a finding. A documented project decision settles taste. It never excuses an escalation trigger.
- Approval is earned: "Approve" means you inspected what you claim to have inspected.

## Severity

| Level | Meaning |
|---|---|
| **P0** | Breaks the main scenario: blocks a task, misleads the user, hides content or a control, risks data loss, or is a systemic failure repeated across screens. All escalation triggers. |
| **P1** | Clearly gets in the way: harms comprehension, speed, consistency or adaptability. |
| **P2** | Polish: isolated, limited task impact. |

Within one level, rank by reach (how many screens one fix repairs) and by cost. A fix in a theme, style, token or shared component outranks the same symptom fixed in one leaf.

## Escalation triggers (P0 on sight, never averaged down)

1. A clickable `View`/Composable with no accessible name (`contentDescription`, text, or `labelFor`/semantics) and not marked decorative.
2. A touch target under **48×48dp** (check bounds in the hierarchy dump, not the icon size).
3. Text sized in `dp` (does not scale) or a fixed-height container that clips text at font scale 1.3–2.0.
4. Content or a control clipped, overlapped or unreachable at **320dp width** or at the largest font + display size.
5. Content drawn under the status bar, navigation bar, display cutout or IME (missing insets handling; edge-to-edge is enforced from targetSdk 35).
6. Body text or an icon/control boundary whose rendered contrast fails: **4.5:1** normal text, **3:1** large text (≥18sp, or ≥14sp bold) and non-text UI.
7. State or meaning carried by colour alone (no text, icon, shape or position backing it up).
8. A destructive action with no confirmation, no undo and no distinct treatment.
9. Truncated text (`ellipsize`, `maxLines`, `TextOverflow.Ellipsis`) with no way to reach the full value.
10. An error message that names no way to recover.
11. A semantic colour used against its meaning (error red on a non-destructive action, "success" colour on a bad number).
12. A state change carried by motion alone, or motion that ignores **Remove animations** (`ANIMATOR_DURATION_SCALE = 0`): custom `Handler`/`Choreographer` loops, Lottie without a check.
13. A user-visible string hardcoded in code/XML instead of `strings.xml`, or a count rendered without `plurals` (`1 дней`, `1 items`).
14. Wrong system language leaking in: `android.R.string.*` labels, platform dialogs in a different language or theme from the app.

The owning domain decides whether the symptom is there; this list decides what it costs. When more triggers fire than the cap allows, list them first and say how many were left out.

## Prefer the cheaper fix

When more than one fix works, propose the earliest that does:

1. **Delete**: the divider that spacing already carries, the animation on a 100-times-a-day action, the wrapper layout, the custom view that a platform widget replaces.
2. **Use the platform**: a Material component (`MaterialButton`, `Chip`, `MaterialAlertDialogBuilder`, `BottomSheetDialogFragment`, `TextInputLayout`, M3 Composables) instead of a hand-made one.
3. **Reuse the project**: an existing style, theme attribute, `@dimen`, `@color`, shape, interpolator.
4. **Correct the value**: the wrong dp, sp, colour pair, duration or interpolator.
5. **Add**: a new token, style, view or helper, only when the above cannot do it.

If the code under review adds what step 1 would delete, that is a finding and its fix is the deletion.

## Consolidate

- One root cause = one row, with every location listed in it.
- At most **15** findings per report. Never pad to the cap; a short report is a valid result.
- Separate per-domain sections are a mistake: merge into one table ranked by severity, then reach.

## Findings table (required format)

Write in the user's language (the project may fix it, see `project.md`).

| # | P | Where | What is wrong (what the user sees) | Fix (cheapest that works) | Evidence |
|---|---|---|---|---|---|
| 1 | P0 | `res/layout/contact_item.xml:42`, `ContactAdapter#bind` | … | … | screenshot `screens/…/02.png` / hierarchy dump / «не проверено визуально» |

Then:

- **Coverage**: one line per domain (accessibility, layout, typography, colour, copy, motion, states, platform fit): `checked: <how>` or `not reviewed: <why>`. A domain is never "clear" if it was not inspected.
- **What holds up**: 2–5 things that are already right, so nobody "fixes" them.
- **Bold ideas** (optional, max 3): bigger product/design moves, kept apart from findings.
- **Verdict**: `Block` (any P0) / `Approve with fixes` (P1 only) / `Approve`.

## Read-only by default

A review request never edits source. Implement findings only when the user asks, then re-run the relevant checks and say what changed.
