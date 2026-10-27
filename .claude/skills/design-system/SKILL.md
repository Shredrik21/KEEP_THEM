---
name: design-system
description: Audit or build the design system of an Android app (Views/XML or Compose) — colour tokens and their semantics, computed contrast matrix, theme attributes vs raw colours, type scale and text appearances, spacing and dimens, shapes and radii, elevation, dark theme, icon style — and find drift where code paints outside the tokens. Use when asked about colours, palette, contrast, fonts, type scale, spacing, tokens, theme, dark mode or "make the UI consistent".
---

# design-system

Tokens are decisions written down once. Drift is every place the code decides again.

## 0. Context

Read `../design/references/project.md` if it exists, then the project's `CLAUDE.md` and its token/design docs. The token doc is the source of truth; code that disagrees is drift unless the developer decides to change the token.

## 1. Inventory (from code)

- **Colours**: `res/values/colors.xml`, `values-night/colors.xml`, `themes.xml` theme attributes (`colorPrimary`, `colorSurface`, `colorOnSurface`…), `res/color/*.xml` state lists; Compose `Color.kt` / `ColorScheme`.
- **Type**: `res/font`, `TextAppearance.*` styles, `textSize` values used in layouts; Compose `Typography`.
- **Spacing and sizes**: `dimens.xml`, and literal `dp` values in layouts (count them).
- **Shapes**: `shapeAppearance*`, `cornerRadius` in drawables and styles; Compose `Shapes`.
- **Elevation, strokes, icons**: elevation values, stroke widths, icon sets (filled/outlined, stroke weight).

## 2. Find drift

Search and count (cite file:line, group by root cause):
- raw hex in layouts/drawables (`#` in `res/layout`, `res/drawable`) and in code (`Color.parseColor`, `0xFF`, `Color.rgb`, `setBackgroundColor`, `setTextColor`, `GradientDrawable` colours);
- `textSize` literals outside text appearances; text in `dp`;
- literal `dp` margins/paddings off the 4dp grid or duplicating a `@dimen`;
- radii not from the shape scale; more than one radius for the same kind of element;
- `@color` used directly where a theme attribute should be (breaks dark theme and dynamic colour);
- tokens defined but unused, and the same value defined twice under different names.

## 3. Measure contrast (computed, never by eye)

```bash
node <this skill dir>/scripts/contrast.js <path/to/colors.xml> [more colors.xml...]
node <this skill dir>/scripts/contrast.js <colors.xml> --fg primary_text,secondary_text --bg background,surface
node <this skill dir>/scripts/contrast.js --pair "#FFFFFF" "#FF8A00"
```

The script resolves `@color/` references, composites alpha over the background, and prints ratios with AA marks: **4.5** normal text, **3.0** large text and non-text UI. Report every text/icon pair actually used on screen (find them in layouts and styles), not just the matrix.

## 4. Check semantics

For each colour token: its meaning (brand, status, success, warning, error, surface, text) and every place it is used. A token used against its meaning is a finding. Status colours carry meaning: never only colour (pair with text/icon/shape).

## 5. Report (audit)

1. Token table: name · value · role · uses · contrast on its usual background · verdict.
2. Drift findings in the review-bar format ([../design/references/review-bar.md](../design/references/review-bar.md)), grouped by root cause, with counts.
3. Proposed changes: missing tokens (spacing scale, radii, durations, text appearances), merges of duplicates, theme-attribute migration. Each with the files it touches.

Read-only by default.

## 6. Build or change tokens (on request)

- Change the token document first (or propose the change to whoever owns it, per `project.md`), then code.
- Add resources in the project's style: `colors.xml` + theme attributes, `TextAppearance.<App>.*` styles, `dimens.xml` spacing steps (`space_4`, `space_8`, … or the project's naming), shape styles; Compose: `ColorScheme`, `Typography`, `Shapes`, a `Spacing` object.
- Replace drift in small, reviewable steps; re-run the contrast script and screenshots of affected screens.
- Follow the project's doc rules for UI changes.
