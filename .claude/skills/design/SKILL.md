---
name: design
description: Entry point of the /design-* skill family for improving the UI of an Android app (Views/XML or Jetpack Compose). Reads the request, names the right design-* skill to run and the order to run several in. Use when the user types /design, asks "how do I improve this screen", "what design skill should I use", or wants a plan for UI work on an Android app.
---

# /design: router for the design-* family

This skill does one thing: it picks which `design-*` skill fits the request and says why. It does not review or build anything itself.

## The family

| Skill | Use it when | Writes code? |
|---|---|---|
| `design-critique` | One hard, honest review of a screen or flow by a single reviewer | No |
| `design-panel` | A screen or the whole app needs several specialist critics in parallel and one merged verdict (costly: spawns subagents) | No |
| `design-review-diff` | Review only what the current uncommitted change or branch did to the UI | No |
| `design-break` | Stress-test a screen with realistic worst-case data, font scale and narrow widths | Only on request |
| `design-states` | Map and render every state of a screen: empty, loading, error, one, many, offline | Only on request |
| `design-designer` | Design a new screen or redesign one, from brief to implemented layout | Yes, after approval |
| `design-variants` | Build 2–4 genuinely different versions of a component or screen and pick one | Yes |
| `design-motion` | Build or review animations, transitions, gestures, haptics | Yes / review |
| `design-system` | Audit or build tokens: colour, contrast, type scale, spacing, shapes, themes | Yes / audit |
| `design-copy` | Write or review interface text: labels, errors, empty states, plurals, tone | Yes / review |

## How to route

1. Read the request and the project context (see "Project context" below).
2. Classify:
   - "is this good / what is wrong / critique / review the screen" → `design-critique`; if the user wants several opinions, the whole app, or a high-stakes decision → `design-panel`.
   - "review my changes / before commit / this branch" → `design-review-diff`.
   - "edge cases / long names / what breaks" → `design-break`.
   - "empty / loading / error states" → `design-states`.
   - "make a new screen / redesign / mockup" → `design-designer`; "show me options" → `design-variants`.
   - "animation / transition / feels stiff / janky" → `design-motion`.
   - "colours / contrast / fonts / spacing / tokens / theme" → `design-system`.
   - "texts / wording / translation / plurals / error message" → `design-copy`.
3. If more than one fits, propose an order. The usual pipeline for a screen:
   `design-critique` (or `design-panel`) → `design-designer` or targeted fixes → `design-break` + `design-states` → `design-review-diff` before handing over for commit.
4. Answer in 3–6 lines: the skill(s), the order, and the one input you still need (which screen, phone connected or not). Then stop and let the user invoke it.

## Shared references (used by every design-* skill)

- [references/review-bar.md](references/review-bar.md): severity P0/P1/P2, Android escalation triggers, cheaper-fix ladder, evidence rules, findings table.
- [references/evidence.md](references/evidence.md): how to see the real screen: code recon, adb screenshots, view hierarchy dump, font scale, narrow width, dark mode, TalkBack checks.
- [references/android-baseline.md](references/android-baseline.md): platform numbers: touch targets, type scale, spacing grid, insets, motion durations, Views and Compose idioms.
- [references/sources.md](references/sources.md): where the ideas come from (MIT-licensed skill collections) and what was adapted.

## Project context

Every design-* skill starts by reading the project's own design rules. Look for, in this order:

1. `references/project.md` next to this file. It exists only in a project copy of the family and **overrides** the generic defaults (where tokens live, where reports go, language, who may edit which docs).
2. The project's `CLAUDE.md` / `AGENTS.md`, and any design docs it points to (tokens, design system, UI registry, ADRs).
3. Theme and resources in code: `res/values/{colors,themes,styles,dimens,strings}.xml`, `res/font/`, or the Compose `Theme.kt` / `Color.kt` / `Type.kt`.

A documented project decision settles matters of taste. It never excuses an escalation trigger from `review-bar.md`.
