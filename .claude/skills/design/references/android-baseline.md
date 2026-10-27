# Android UI baseline

Platform numbers and idioms the design-* skills use when a project has no rule of its own. A project token always wins over this file, unless it trips an escalation trigger.

## Size and touch

- Touch target ≥ **48×48dp**, at least **8dp** apart. Visual icon 24dp; pad the rest (`minWidth/minHeight`, `TouchDelegate`, `Modifier.minimumInteractiveComponentSize()`).
- Spacing grid **4dp**; common steps 4 / 8 / 12 / 16 / 24 / 32. Screen side margin 16dp (phones), 24dp on wide layouts.
- List rows: one line 56dp, two lines 72dp, three lines 88dp (M3). Avatars 40dp in lists.
- Buttons: height 40dp (M3 default) to 48–56dp for primary actions; corner radius from the shape scale, not ad hoc.
- FAB 56dp, extended FAB 56dp high; keep 16dp from screen edges and do not cover the last list row (add bottom padding = FAB height + 16dp).

## Type

- Text in **sp**, never dp. Material 3 type scale (sp / line height): Display L 57/64, M 45/52, S 36/44; Headline L 32/40, M 28/36, S 24/32; Title L 22/28, M 16/24, S 14/20; Body L 16/24, M 14/20, S 12/16; Label L 14/20, M 12/16, S 11/16.
- Body text ≥ 14sp, secondary ≥ 12sp. All-caps only for short labels/overlines with letter spacing ~0.08em.
- Numbers that update or align in columns: tabular figures (`android:fontFeatureSettings="tnum"`, Compose `fontFeatureSettings = "tnum"`).
- Line length 40–70 characters for reading text; use `maxWidth` on wide screens.
- Font scale up to **200%** (Android 14 nonlinear scaling): wrap, scroll, never clip.

## Colour

- Contrast: 4.5:1 normal text, 3:1 large text and non-text UI (icons, outlines, focus).
- Use theme attributes (`?attr/colorPrimary`, `?attr/colorOnSurface`, `MaterialTheme.colorScheme.*`) instead of raw `@color` in layouts, so dark theme and dynamic colour work.
- Every surface colour has its "on" colour. Never put text on a status/brand fill without checking the pair.
- Dark theme: surfaces are dark grey, not pure black, unless it is a deliberate OLED design; elevation shows as lighter surface tones in M3.

## Insets and system UI

- Edge-to-edge is the default from targetSdk 35: apply `WindowInsetsCompat.Type.systemBars()`, `displayCutout()`, `ime()` via `ViewCompat.setOnApplyWindowInsetsListener` / `Modifier.windowInsetsPadding`.
- Forms: the focused field must stay above the keyboard (`adjustResize` or IME insets).
- Predictive back (Android 14+): `OnBackPressedCallback`, no custom back that fights the gesture.

## Motion

- Durations (M3): short 50–200ms (selection, small toggles), medium 250–400ms (cards, sheets, shared axis), long 450–600ms only for large full-screen transitions. UI motion that runs often stays ≤ 300ms.
- Easing: emphasized decelerate for entering (`FastOutSlowIn`/`LinearOutSlowIn`, M3 `EmphasizedDecelerate` cubic(0.05, 0.7, 0.1, 1.0)), accelerate for exiting, standard for on-screen moves. Never accelerate-only on something the user waits for.
- Prefer `ViewPropertyAnimator`, `MaterialContainerTransform`/`MaterialSharedAxis`, `TransitionManager`, `SpringAnimation` (`androidx.dynamicanimation`) for Views; `animate*AsState`, `AnimatedVisibility`, `updateTransition`, `spring()` for Compose.
- Animate `alpha`, `translationX/Y`, `scaleX/Y`, `rotation`: cheap. Animating `layoutParams`/size every frame forces re-layout.
- Haptics: `View.performHapticFeedback(HapticFeedbackConstants.CONFIRM / CLOCK_TICK / LONG_PRESS)` for meaningful moments only.
- Respect Remove animations: `ValueAnimator.areAnimatorsEnabled()`; Compose animations follow the system scale automatically.

## Components (prefer the platform)

| Need | Views | Compose |
|---|---|---|
| Dialog | `MaterialAlertDialogBuilder` | `AlertDialog` |
| Sheet | `BottomSheetDialogFragment` | `ModalBottomSheet` |
| Input | `TextInputLayout` + `TextInputEditText` | `OutlinedTextField` |
| Feedback with undo | `Snackbar` with action (≥ 4s for actions) | `SnackbarHost` |
| Choice | `ChipGroup` + `Chip` | `FilterChip` / `SegmentedButton` |
| List | `RecyclerView` + `ListAdapter` + `DiffUtil` | `LazyColumn` with keys |
| Empty / loading | dedicated view in the same container, not a Toast | same |

## Strings

- Every visible string in `strings.xml`; counts through `<plurals>` + `getQuantityString` / `pluralStringResource`. Russian needs `one`, `few`, `many` (and `other`): 1 день, 2 дня, 5 дней, 21 день.
- Format with placeholders (`%1$s`), never concatenation, so translations can reorder words.
- Truncation with `ellipsize` only where the full value is reachable elsewhere.
