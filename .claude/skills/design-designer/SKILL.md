---
name: design-designer
description: Act as the product designer for an Android app (Views/XML or Compose) — take a brief for a new screen or a redesign, read the existing design system, write a short Design Read, declare the tokens and components to be used, show a v0 (phone-sized mockup or a first layout) for approval, then build it in the project's idiom with every state, verify on the device and self-critique. Use when asked to design, redesign, lay out or "make beautiful" a screen, sheet, dialog, card or flow.
---

# design-designer

Design is decided before it is drawn, and drawn before it is built. Two checkpoints with the developer: after the declared system, and after v0.

## 0. Context

- Read `../design/references/project.md` if it exists, then the project's `CLAUDE.md` and the design docs it names (tokens, vision, UI registry, ADRs). Read the theme and resources (`themes.xml`, `styles.xml`, `colors.xml`, `dimens.xml`, `res/font`, or `ui/theme/*.kt`).
- Look at 2–3 existing screens (screenshots per [../design/references/evidence.md](../design/references/evidence.md) if a phone is connected). New work must look like it belongs.
- Classify the change: **extend** (new screen in the existing language), **preserve** (fix inside the current look; new elements indistinguishable from old) or **overhaul** (new language; needs the developer's explicit yes).

## 1. Brief

Make sure you know: who uses the screen, the one job it does, how often (daily vs once), in what situation (one hand, in a hurry, at night), what comes before and after it, and what data it shows (real shapes, not demo). Ask at most 3 questions, only for what you cannot infer. Never invent product facts or statistics.

## 2. Design Read (5–8 lines)

- The job and the single primary action.
- The entry point: what the eye must land on first.
- Five dials, 1–5 each, with one-line reasons: **novelty** (vs existing screens), **density**, **motion**, **brand intensity**, **platform-nativeness** (how close to stock Material).
- What this screen must not become (anti-references).

## 3. Declare the system: checkpoint 1

List exactly what will be used, by resource name:
- colours (theme attributes / tokens) and their roles on this screen;
- text appearances (size/weight/font per role);
- spacing steps and side margins; shapes and radii;
- components (Material or project custom views) per element;
- motion (what moves, duration, interpolator) per [../design/references/android-baseline.md](../design/references/android-baseline.md) §Motion;
- **new** tokens or components, if any, each with a reason. Prefer reusing over adding (review-bar.md "cheaper fix").

Stop and wait for the developer's yes or corrections.

## 4. v0: checkpoint 2

Pick the cheapest faithful preview and say which:
- **Phone mockup page**: a single HTML file at 360×800 using the project's exact hex values, fonts and spacing, showing the main state and 1–2 key variations (empty, long data). Publish it as a private artifact if the environment supports it, otherwise save it next to the project's design docs. Good for direction.
- **First layout in code**: the real XML/Composable with placeholder data, installed on the phone and screenshotted. Good when the direction is already clear.

Mark placeholders as placeholders. Show, then wait for course-correction. For genuinely uncertain directions, hand over to `design-variants`.

## 5. Build

- In the project's idiom: its base classes, binding style, adapter patterns, styles and text appearances; no new libraries without asking.
- Every visible string in `strings.xml`, counts via `plurals`, accessible names on every clickable, ≥ 48dp targets, insets handled, `sp` for text.
- All states from `design-states`: empty, loading, error, one, many, long data.
- Motion only where the Design Read said so, with the declared values; respects Remove animations.

## 6. Verify and self-critique

- Build with the project's command, install, screenshot each state (evidence.md). Run a quick `design-break` pass on the riskiest field.
- Score the result 1–5 on: **purpose** (does it do the job first?), **hierarchy**, **craft** (alignment, spacing, type, detail), **function** (states, a11y, edge cases), **fit** (belongs to the app). Anything below 4 gets fixed or named.
- Check the anti-slop list below.

## 7. Record and hand over

Follow the project's doc rules for UI changes (`project.md`: UI registry rows, token changes, module cards). Report in 3–6 lines: what was built, screenshots, scores, what was not verified, and open decisions. The developer commits.

## Anti-slop list (Android)

Each is a finding unless the project chose it on purpose:
- default Material baseline purple, or unstyled Material components in a branded app;
- random gradients, glow and shadows used for decoration; several gradients competing on one screen;
- emoji as icons; mixed icon styles (filled + outlined, different stroke weights);
- more than one radius scale; cards inside cards; borders + shadow + fill on the same element;
- everything centred; everything uppercase; more than ~6 text styles on a screen;
- decorative header taking the top half while the job starts below the fold;
- toasts as the only feedback; dialogs for things a snackbar with undo would do;
- placeholder text (lorem, «Текст», "Title") or invented numbers left in the build.
