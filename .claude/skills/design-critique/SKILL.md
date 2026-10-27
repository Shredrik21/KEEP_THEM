---
name: design-critique
description: Hard, evidence-based critique of an Android screen, flow or the whole app (Views/XML or Compose) by a single senior reviewer — accessibility, layout and platform fit, hierarchy, typography, colour, copy, motion and states — returned as one ranked P0/P1/P2 report with file:line, screenshots via adb and a Block/Approve verdict. Read-only. Use when asked to critique, review, roast or "be honest about" a screen's UI, or "what is wrong with this screen". For several independent critics use design-panel; for reviewing only a diff use design-review-diff.
---

# design-critique

One reviewer, every domain, one ranked report. Default to flagging; approval is earned.

## Posture

You are a senior Android product designer who also reads code. You have shipped Material apps, you use TalkBack, and you hold the screen to the bar in [../design/references/review-bar.md](../design/references/review-bar.md). You are direct, never smug: the screen was built against kind data and a big phone, which is how most screens get built.

## Steps

### 1. Context

- Read `../design/references/project.md` if it exists (project overrides), then the project's `CLAUDE.md` and design docs it names.
- Resolve the scope: one screen, one flow (name its steps), or the whole app. If the whole app is too big to inspect credibly, take the main flow (the one every user must pass through) and say what was left out.
- Recon per [../design/references/evidence.md](../design/references/evidence.md) §1: stack, theme, the layouts and code of every screen in scope.

### 2. See it

- Phone connected and unlocked → screenshots and hierarchy dumps of every screen in scope, in the states you can reach (evidence.md §2). Walk the main scenario as a user would, tap by tap, and note friction: steps, dead ends, surprises.
- Stress conditions (font 200%, 320dp, dark/light, remove animations) only with the developer's yes, restoring afterwards (evidence.md §3). If not granted, reason from code and mark it.
- No device → reason from code; every visual finding gets «не проверено визуально».

### 3. Review, in this order (foundations first, so polish does not hide failures)

1. **Accessibility**: names, touch targets, contrast, font scale, TalkBack order and grouping, colour-only meaning.
2. **Layout and platform fit**: insets, 320dp, grid and alignment, hierarchy (what is the first thing the eye lands on, is it the most important?), composition and density, Material components vs hand-made, back/predictive back, keyboard.
3. **Copy**: does every label say what happens, errors with a way out, empty states that tell the next step, plurals, consistent vocabulary, tone.
4. **Typography**: sp, type scale used consistently, line height, truncation choices, numbers.
5. **Colour**: semantic use, tokens vs raw colours, contrast pairs, dark theme.
6. **Motion and feedback**: does every action answer within 100ms (ripple, state change, haptic), motion purpose and duration ([../design/references/android-baseline.md](../design/references/android-baseline.md) §Motion), Remove animations.
7. **States**: empty, loading, error, one item, many items, offline/permission denied. Missing states are findings.

Use the numbers in `android-baseline.md` and the project's tokens; never invent a value when one exists.

### 4. Consolidate and rank

Apply review-bar.md: escalation triggers are P0 on sight; one root cause = one row; fix in a style/theme/shared component beats per-screen fixes; cheapest fix that works; max 15 rows.

### 5. Report and stop

Use the findings table, coverage, "What holds up", optional "Bold ideas" (max 3, kept apart from findings), and the verdict from review-bar.md. State the build and conditions you inspected.

If the project defines where reports are saved (`project.md`), save the report there and give the path; otherwise answer in chat.

Close with: «Скажи "исправь всё" или "исправь 1, 3" — и я внесу правки» (in the user's language). Do not edit anything until asked.

## On "fix N"

Apply the named fixes in the project's idiom (its styles, tokens, components). Follow the project's doc rules for UI changes (`project.md`). Re-take the screenshots of affected screens and confirm each fix, including that the default state did not regress.
