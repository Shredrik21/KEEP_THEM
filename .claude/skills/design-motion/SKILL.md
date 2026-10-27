---
name: design-motion
description: Build or review motion in an Android app (Views or Compose) — screen and sheet transitions, list changes, press feedback, state changes, gestures, springs, haptics — deciding in order whether it should animate at all, its purpose, which API, which properties, duration and interpolator, interruption and Remove-animations behaviour; reviews return a Before/After/Why table and a Block/Approve verdict. Use when asked to animate something, add a transition, make the app "feel alive", or fix motion that is janky, slow, stiff or flickers.
---

# design-motion

Motion is a tool for orientation and feedback, not decoration. The strongest move is often to delete an animation.

Read `../design/references/project.md` if it exists and the project's design docs (they may fix durations and signature motions). Values come from [../design/references/android-baseline.md](../design/references/android-baseline.md) §Motion unless the project has its own.

## Building: decide in this order

1. **Should it animate at all?** How often is it seen? 100+ times a day (tab switch, checkbox, list tap) → no animation or ≤ 150ms. Tens a day → short and quiet. Occasional (open a sheet, add an item) → standard. Rare (first run, a milestone) → may delight.
2. **Purpose** (name one): spatial continuity (where did it come from / go), state change, feedback to an action, drawing attention, masking a load. No purpose → no animation.
3. **API** (prefer the highest level that does it):
   - Views: `ViewPropertyAnimator` (`view.animate()`), `TransitionManager.beginDelayedTransition` for layout changes, `MaterialSharedAxis`/`MaterialFadeThrough`/`MaterialContainerTransform` for screens and containers, `SpringAnimation` for gesture-driven and interruptible motion, `RecyclerView.ItemAnimator` + `DiffUtil` for lists, `MotionLayout` only for choreographed scenes, `ValueAnimator` for custom drawing (custom views).
   - Compose: `animate*AsState`, `AnimatedVisibility`, `AnimatedContent`, `updateTransition`, `Animatable` for gestures, `spring()` specs, `Modifier.animateItem()` in lazy lists.
4. **Properties**: `alpha`, `translationX/Y`, `scaleX/Y`, `rotation` (cheap). Avoid animating size/margins/`layoutParams` per frame; use a transition or scale instead. Never scale from 0: start at 0.9–0.95 with alpha 0. Popovers/menus grow from their anchor (`pivotX/Y`), dialogs stay centred.
5. **Duration and interpolator**: enter with decelerate (`FastOutSlowInInterpolator`, `LinearOutSlowInInterpolator`, M3 emphasized decelerate `PathInterpolator(0.05f, 0.7f, 0.1f, 1f)`), exit with accelerate and shorter (≈ 2/3 of enter), on-screen moves with standard (`PathInterpolator(0.2f, 0f, 0f, 1f)`). Small 100–200ms, medium 250–350ms, full-screen ≤ 500ms. Linear only for progress and continuous rotation.
6. **Interruption**: rapid or gesture-driven motion must retarget from the current value (springs, `animate()` which cancels and continues), not restart from the beginning. Cancel animators in `onDetachedFromWindow`/`onDestroyView`.
7. **Asymmetry**: deliberate actions (hold to confirm, a destructive press) animate slower; the system's response snaps.
8. **Groups**: stagger 30–60ms per item, cap the total under ~300ms; do not stagger 50 rows.
9. **Remove animations**: end state must be correct and readable with `ANIMATOR_DURATION_SCALE = 0`; check `ValueAnimator.areAnimatorsEnabled()` for custom loops; never carry meaning only in motion.
10. **Haptics**: `performHapticFeedback(HapticFeedbackConstants.CONFIRM / REJECT / CLOCK_TICK)` for confirmations and detents only.

Then implement, run on the device, and judge it at normal speed and at `animator_duration_scale 5` (with the developer's yes; restore to 1, see evidence.md §3).

## Reviewing: ten standards (each violation is a finding)

1. Justified: every animation has a purpose from step 2.
2. Frequency-appropriate (step 1).
3. Responsive easing: no accelerate-only on entering elements, no linear UI motion.
4. Frequent UI ≤ 300ms; longer needs a reason.
5. Physically correct origin; no scale from 0.
6. Interruptible where triggered rapidly or by gesture.
7. Cheap properties; no per-frame layout.
8. Remove animations respected; no motion-only state.
9. Asymmetric timing for deliberate actions.
10. Cohesion: one motion language across the app (same durations and curves for the same kind of move).

Flag on sight: `LinearInterpolator` on UI; `AccelerateInterpolator` on entry; durations ≥ 400ms on frequent UI; `setDuration` scattered as magic numbers instead of shared constants/`@integer` resources; animating `height` via `layoutParams` in an `addUpdateListener`; `notifyDataSetChanged()` causing list flashes; `Handler.postDelayed` chains as animation; animation on every tab switch.

Remedy order: delete → reduce → fix easing → fix origin → make interruptible → move to cheap properties → asymmetric timing → polish (stagger, shared element) → Remove-animations and cohesion.

## Output

- Building: what was added, values used, where they live (prefer shared constants or `res/values/integers.xml`), device check done or not.
- Reviewing: table **Before | After | Why** with file:line and exact values, then grouped commentary (feel-breaking → removals → performance → interruption/timing → origin/cohesion → accessibility) and a verdict: **Block** (feel-breaking regression, motion on a high-frequency action, motion-only state, per-frame layout with an easy fix) or **Approve**.

Follow the project's doc rules for UI changes (`project.md`).
