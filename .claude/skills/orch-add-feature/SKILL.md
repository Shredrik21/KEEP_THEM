---
name: orch-add-feature
description: Orchestrate building a brand-new feature end to end — research, plan, TDD implementation, review, and a gated handoff (the developer commits) — by delegating each phase to the matching agent in .claude/agents. Use when adding a capability that does not exist yet.
metadata:
  origin: ECC (adapted for KEEP_THEM)
---

# orch-add-feature

Actor · action · target: **orch · add · feature**. Thin wrapper over the shared
engine in [`orch-pipeline`](../orch-pipeline/SKILL.md).

## When to Use

- The user wants a capability that does **not exist yet** ("add", "build",
  "implement", "support …").
- It is net-new behavior — not a correction (`orch-fix-defect`) and not an
  alteration of existing behavior (still this skill, but amend the existing tests to the new spec first).

## Operation settings

- **Default size floor:** standard — run Research + Plan unless clearly small.
- **Phase mask:** 0 → 1 → 2 → 4 → 5 → 6 (skip 3 Scaffold; that is MVP-only).
- **First move (phase 4):** write *new* failing tests for the new behavior, then
  implement to green.

## How It Works

1. Run the `orch-pipeline` engine with the settings above.
2. Classify size first; small / trivial features collapse toward 4 → 5 → 6.
3. Stop at **Gate 1** (plan approval) and **Gate 2** (handoff: the developer commits).
4. Add `security-reviewer` if the feature touches a security trigger.


## Example

```
orch-add-feature: log a call with a contact (phase 5)
→ read STATUS + phase card → plan task_list  [GATE 1: approve]
→ TDD each task (JUnit) → code-review
→ /sync-docs → handoff  [GATE 2: developer commits feat:]
```
