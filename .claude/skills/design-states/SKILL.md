---
name: design-states
description: Map every state an Android screen or component can be in (empty, first run, loading, content, one item, many, partial, error, offline, permission denied, after delete/undo, disabled, selected, long data) from its ViewModel/UI state and code, find states with no designed UI, design them, and render each one for review via a debug-only switch or Compose previews with screenshots. Use when asked about empty/loading/error states, "what states does this screen have", or when a screen feels unfinished.
---

# design-states

A screen is designed when every state it can reach is designed. Most screens are designed in one: "content, normal data".

## 1. Context

Read `../design/references/project.md` if it exists, the project's `CLAUDE.md` and design docs. Read the screen's layout, Fragment/Composable, ViewModel/UI state, adapter, and the repository calls it depends on.

## 2. Map the states

Build the matrix from code, not imagination:

| State | Reachable how (file:line) | Current UI | Designed? |
|---|---|---|---|

Check each of these and keep the ones that apply:
- **First run / empty**: nothing yet. What is it for, and the one action to start.
- **Loading**: first load vs refresh; skeleton vs spinner; how long before it shows (avoid flashes under ~300ms).
- **Content**: normal; **one item**; **many** (scroll, sections); **partial** (some fields missing).
- **Filtered to nothing** / **search with no results**: different from empty; offer to clear the filter.
- **Error**: what failed, a way to recover (retry, edit, contact), content kept if possible.
- **Offline / slow network**, **permission denied** (and "don't ask again"), **feature disabled**.
- **After an action**: success feedback, undo window, item removed, last item handled ("all done" state).
- **Interactive element states**: default, pressed, focused, selected, disabled, loading (button busy), error (field).
- **Long data**: the worst-case row (see `../design-break/catalog.md`).

## 3. Design the missing ones

For each undesigned state: the message (in the project's voice; see `design-copy`), the illustration/icon if the project uses them, the action, and where it sits (same container, no layout jump). Use existing tokens and components. Empty and error states never use a Toast as the only surface.

## 4. Render and review (on request, or when the user asked to see them)

- **Views**: a debug-only switch that forces the UI state (dev menu, intent extra, or a fake repository in `src/debug`), then screenshots of each state per [../design/references/evidence.md](../design/references/evidence.md).
- **Compose**: a `PreviewParameterProvider` over the UI state, one preview per state.

Nothing state-forcing ships to release builds.

## 5. Report

The matrix with a screenshot path per state, the list of states that were missing and what you propose for each, and open decisions. Implement only when asked; then follow the project's doc rules for UI changes.
