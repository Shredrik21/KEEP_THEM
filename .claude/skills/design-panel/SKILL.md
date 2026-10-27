---
name: design-panel
description: Panel of specialist UI critics for an Android app — runs 6 independent subagent critics in parallel (accessibility, layout & platform, typography & copy, colour & brand, motion & feedback, worst-case user), each with its own expertise and checklist, on the same screenshots and code, then verifies and merges their findings into one ranked P0/P1/P2 verdict with disagreements surfaced. Read-only and costly (spawns subagents); only runs when explicitly invoked.
disable-model-invocation: true
---

# design-panel

A consilium: several narrow experts look at the same evidence independently, then one chair verifies, merges and ranks. Independence is the point: critics must not see each other's findings.

## Roster

| Critic | File | Owns |
|---|---|---|
| Accessibility | [critics/accessibility.md](critics/accessibility.md) | TalkBack, targets, contrast, font scale, colour-only meaning |
| Layout & platform | [critics/layout-platform.md](critics/layout-platform.md) | Hierarchy, composition, density, insets, Material fit, navigation |
| Typography & copy | [critics/type-copy.md](critics/type-copy.md) | Type scale, truncation, all interface text, plurals, tone |
| Colour & brand | [critics/colour-brand.md](critics/colour-brand.md) | Colour semantics, tokens, contrast pairs, brand consistency, theme |
| Motion & feedback | [critics/motion-feedback.md](critics/motion-feedback.md) | Response to every action, motion, haptics, affordance |
| Worst-case user | [critics/worst-user.md](critics/worst-user.md) | Main scenario friction, edge-case data, missing states |

Options (from the invocation arguments):
- `quick` → 3 critics: Accessibility, Layout & platform, Worst-case user.
- `+newcomer` → add a 7th critic: a first-time user who has never seen the app (use worst-user.md with the "newcomer" persona section only).
- `only <critic,...>` → run just those.

## Steps

### 1. Chair prepares one shared evidence pack (you, not the critics)

Only the chair touches the device, so critics never fight over adb.

- Read `../design/references/project.md` if it exists, then the project's `CLAUDE.md` and design docs.
- Resolve scope (screen / flow / app) and list the files: layouts, Fragments/Activities/Composables, adapters, custom views, theme, colors, dimens, strings.
- Capture evidence per [../design/references/evidence.md](../design/references/evidence.md): screenshots + hierarchy dumps of each screen and reachable state; stress conditions only with the developer's yes, restoring afterwards. Save to the project's screenshots folder (`project.md`) or a scratch directory.
- Write a short **brief** file (`<evidence dir>/panel-brief.md`): scope, stack, file list, screenshot list with what each shows, conditions, build hash, project rules that settle taste (tokens, vocabulary, decided ADRs).

### 2. Launch the critics in parallel

One message, one `Agent` call per critic (`subagent_type: general-purpose`; `model: sonnet` is enough for critics unless the user asked otherwise). Each prompt contains:

1. "You are <critic>. Read and follow `<absolute path to critics/<file>.md>`."
2. "Read the shared bar `<absolute path to ../design/references/review-bar.md>` and baseline `<…/android-baseline.md>`."
3. "Read the brief `<absolute path to panel-brief.md>`, look at every listed screenshot with the Read tool, and read the listed source files you need."
4. "Read-only: do not edit files, do not run adb or change device settings."
5. "Return only: your findings table (max 8 rows, review-bar format, your domain only, each with file:line and evidence), one coverage line, up to 3 'holds up' items, and at most 1 bold idea. Language: <user's language>."

Do not include other critics' output in any prompt.

### 3. Chair verifies

For every P0 and every finding that two critics contradict: open the cited file:line and the screenshot yourself. Drop findings whose evidence does not hold (say how many were dropped and why, in one line). A critic's claim is a lead, not a fact.

### 4. Chair merges

- Same root cause from several critics → one row, list who raised it (`A11y + Layout`). Agreement across critics raises confidence, not severity.
- Disagreements (e.g. Layout wants denser rows, Accessibility wants 72dp) → a **Decisions for you** section: both positions in one line each, your recommendation and why.
- Rank by review-bar.md: triggers first, then P0, P1, P2; within a level by reach. Cap 15 rows; say how many were cut.

### 5. Report and stop

Sections, in the user's language:
1. **Scope and evidence**: what was inspected, conditions, build, critics that ran.
2. **Findings** (merged table, with a "Who" column).
3. **Decisions for you**.
4. **Coverage** per domain (from critics' lines).
5. **What holds up**.
6. **Bold ideas** (best 3 across critics).
7. **Verdict**: Block / Approve with fixes / Approve.

Save the report where `project.md` says (otherwise answer in chat), and close with «Скажи "исправь всё" или "исправь 1, 3"». Do not edit anything until asked; on "fix N" behave as `design-critique` does.
