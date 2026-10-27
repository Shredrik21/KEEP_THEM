---
name: design-variants
description: Build 2–4 genuinely different versions of an Android screen or component (Views/XML or Compose) — different structure, not colour tweaks — show them side by side (phone-sized mockup page with a switcher, debug-only in-app switch, or Compose previews), help pick one, then promote the winner and delete the rest. Only runs when explicitly invoked.
disable-model-invocation: true
---

# design-variants

Options exist to make a decision easier. Three versions that differ only in colour are one version.

## 1. Context and the question

- Read `../design/references/project.md` if it exists, the project's `CLAUDE.md`, design docs and theme.
- Name the decision the variants should settle in one sentence ("How should the contact row show urgency?"). If you cannot, ask.
- Read the current implementation; it is variant **A (current)** unless the user says otherwise.

## 2. Design the variants

2–4 variants, each a different answer to the question. Differ on at least one of: structure (list vs cards vs grouped), hierarchy (what is first), density, interaction (tap vs swipe vs expand), information shown. For each, write: name, one-line idea, what it optimises, what it sacrifices.

All variants use the project's tokens and components; none needs new libraries. Use realistic data, including one worst-case row (see `../design-break/catalog.md`).

## 3. Show them (pick the cheapest that answers the question)

- **Mockup page**: one HTML file at 360×800 with a segmented switcher (A / B / C), project hex values and fonts, the same data in each. Publish as a private artifact if available; otherwise save it beside the design docs. Fast, no build.
- **In-app debug switch**: variant layouts (`layout/<name>_variant_b.xml`) or Composables selected by a debug-only flag (`BuildConfig.DEBUG` + a dev menu or intent extra). Install and screenshot each per [../design/references/evidence.md](../design/references/evidence.md). Best when feel (touch, scrolling, motion) matters.
- **Compose previews**: one `@Preview` per variant in the same file. Cheapest for Compose, but static.

## 4. Compare

A table: variant · idea · strengths · weaknesses · risks (a11y, font scale, 320dp, long data) · effort to build. Give your recommendation and why, in two lines. Let the developer flip through and choose.

## 5. Promote and clean up

On a choice: make the winner the real implementation, delete the other variants and the switch (nothing variant-related ships), run the build, screenshot, and follow the project's doc rules for UI changes. Record the decision and the rejected options in one line where the project keeps design decisions (`project.md`), so nobody re-litigates it.
