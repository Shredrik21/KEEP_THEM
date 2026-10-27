---
name: design-review-diff
description: Review an Android change (uncommitted work, a branch, a commit range or a PR) only for the UI problems it introduced or regressed — accessibility, layout, insets, typography, colour, copy, motion, states — with each finding labelled Introduced / Regression / Pre-existing and a Block/Approve verdict. Read-only. Use before handing UI work over for commit, or when asked "review my UI changes", "check this diff's UI". For a whole screen regardless of the change use design-critique.
---

# design-review-diff

Judge the change, not the whole app. A problem that was there before is not this change's fault.

## 1. Resolve the scope (never guess)

- Target named (branch, range, PR, commit) → use it.
- Otherwise: commits ahead of the merge base with the main branch **plus** uncommitted changes; if none, the dirty working tree; if nothing, say so and offer: last commit, a named range, or `design-critique` on a screen. Do not invent `HEAD~1`.
- Record `BASE` and `HEAD`. Exclude generated files, build output, binaries, lockfiles.
- Read-only on git: no checkout, switch, stash or reset.

## 2. Expand files to surfaces

A changed file is evidence; the subject is the screen it renders in.

| Changed | Surfaces to review |
|---|---|
| `res/layout/x.xml`, a Composable | screens that include/inflate/call it (one hop) |
| `styles.xml`, `themes.xml`, `colors.xml`, `dimens.xml`, `Theme.kt`, shared components, custom views | every consumer (two hops), capped at 5 screens; say how many were skipped |
| `strings.xml` | every screen showing the changed strings |
| Fragment/Activity/ViewModel/adapter | the screen it drives |
| `res/anim`, animator code | the transitions it runs in |

## 3. Read removed lines too

`-` lines can remove safety: a deleted `contentDescription`, `minHeight="48dp"`, inset listener, `plurals` usage, confirmation dialog, `ellipsize` fallback. A removal is a regression only if nothing replaces it.

## 4. Review

Apply [../design/references/review-bar.md](../design/references/review-bar.md) to the surfaces, using [../design/references/android-baseline.md](../design/references/android-baseline.md) for values and the project's tokens (`../design/references/project.md` if it exists, then the project's `CLAUDE.md`). If a phone is connected and the change is installed, take screenshots of the affected screens per [../design/references/evidence.md](../design/references/evidence.md); otherwise mark visual findings «не проверено визуально».

Check intent: compare the change with its commit messages, the task/phase card if the project has one, and the request. Flag incomplete work: a new state without its empty/error variant, a new string without its plural or locale, a new colour without a token, a new clickable without a name.

## 5. Classify every finding

- **Introduced**: new code causes it.
- **Regression**: something that worked at `BASE` no longer works.
- **Pre-existing**: present at `BASE` (check with `git blame`/`git show BASE:path`). Report at most 3, labelled "not this change", highest severity first.

Verdict counts only Introduced and Regression. A change whose only findings are Pre-existing is `Approve`.

## 6. Report

1. **Scope**: target, BASE..HEAD, files in scope, exclusions, surfaces expanded.
2. **Findings** table (review-bar format plus a **Status** column).
3. **Pre-existing** (≤ 3).
4. **Docs drift**: UI changes the project's rules say must be recorded (see `project.md`: UI registry, design tokens, module cards) but were not.
5. **Verdict**: Block / Approve with fixes / Approve.

Read-only. Fix only when asked.
