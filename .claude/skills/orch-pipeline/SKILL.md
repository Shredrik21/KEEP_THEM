---
name: orch-pipeline
description: Shared orchestration engine behind the orch-* skill family — the gated Research-Plan-TDD-Review-Docs-Handoff pipeline, size classifier, agent map, and two human gates (plan approval, handoff for the developer's commit) that orch-* operation skills delegate to. Use indirectly via orch-add-feature, orch-fix-defect or orch-refine-code; read directly only when tuning shared phases.
metadata:
  origin: ECC (adapted for KEEP_THEM)
---

# Orchestrator Pipeline (shared engine)

The `orch-*` skills are thin wrappers. They do not re-implement any work — they
classify the request, choose which phases of *this* pipeline run, and delegate
each phase to an agent in `.claude/agents/`. This file is that pipeline.

> Invoke an operation skill (`/orch-add-feature`, `/orch-fix-defect`,
> `/orch-refine-code`) rather than this engine directly.

## KEEP_THEM adaptation (overrides the upstream ECC text)

- Stack: Android, Java 21, Views, Room, Gradle. Build: `./gradlew :app:assembleDebug`.
  Unit tests: `./gradlew :app:testDebugUnitTest` (JUnit). On-device checks are done
  by the developer on a physical phone over adb.
- **Claude never commits or pushes.** Phase 6 is a handoff: show the diff summary
  and a proposed conventional commit message; the developer commits.
- Specification is part of done: phase 5b updates `docs/` (run `/sync-docs`).
- Read `docs/STATUS.md` and the current `docs/phases/phase-N.md` at intake; they
  define scope and the DoD.
- Only the agents copied into this repo exist in cloud sessions: `code-explorer`,
  `planner`, `tdd-guide`, `code-reviewer`, `java-build-resolver`. Do not call other
  ECC agents or commands; do the step inline if an agent is missing.

## When to Use

- Loaded indirectly whenever an `orch-*` operation skill runs.
- Read directly only when tuning the shared phases, gates, or agent map.

## The operation family

| Skill | Operation | Trigger | First move |
|-------|-----------|---------|------------|
| `orch-add-feature` | feature | capability does not exist yet | research + plan a new slice |
| `orch-fix-defect` | fix | broken; behavior is wrong | reproduce as a failing test, then fix |
| `orch-refine-code` | refactor | behavior stays, structure improves | restructure while keeping tests green |

A request that alters working behavior is handled by `orch-add-feature` with
"amend existing tests to the new spec first" as its first move.

## Step 0 — Classify size (right-sizing)

Ceremony scales to blast radius. Score the request on three signals, take the
**highest** tier any signal reaches, and state the result in one line so the user
can override:

| Tier | Files touched | New dependency / contract | Design ambiguity | Phases that run |
|------|---------------|---------------------------|------------------|-----------------|
| trivial | 1, a few lines | none | none — the change is obvious | 4 → 5 → 6 |
| small | 1 file / 1 function | none | clear once you read the code | (1 light) → 4 → 5 → 6 |
| standard | 2–5 files | maybe a new internal module | one real choice to make | 1 → 2 → 4 → 5 → 6 |
| large | many / cross-cutting | new external dep, Room schema change, or a spec doc | multiple open questions | 1 → 2 → 4 → 5 → 6 |

Phase 0 (Intake) always runs. Anything touching a security trigger (below), the
Room schema or a public contract is **at least** standard.

## The phases

- **0. Intake** — restate the request; read `docs/STATUS.md`, the phase card and
  the cards of affected modules in `docs/modules/`. If a card disagrees with the
  code, the code wins and the card gets fixed in 5b.
- **1. Research & Reuse** — check `docs/LIBRARIES.md` and official Android/AndroidX
  docs before adding code or a dependency. Prefer a proven library over net-new
  code. Skip for trivial work.
- **2. Plan** — delegate to the `planner` agent. Output a `task_list` ordered as
  thin vertical slices. → **GATE 1.**
- **4. Implement (TDD)** — drive each task through the `tdd-guide` agent:
  red → green → refactor with JUnit. Honor the operation's first-move rule.
  Build breaks go to `java-build-resolver`.
- **5. Review** — `code-reviewer` agent. Review Java/Android specifics inline
  (lifecycle leaks, main-thread DB access, Room migrations).
- **5b. Docs** — run `/sync-docs` and update every card it lists, plus
  `DATA_MODEL.md` / `LIBRARIES.md` / `ARCHITECTURE.md` / `DECISIONS.md` when touched.
- **6. Handoff** — present the diff summary, the docs updated, and proposed
  conventional commit messages (`feat:` / `fix:` / `refactor:` …). → **GATE 2.**

## The two gates

This family is **gated, not autonomous**:

1. **GATE 1 — after Plan.** Present the `task_list`; do not write implementation
   code until the user approves.
2. **GATE 2 — handoff.** Present the diff summary and proposed messages. Never run
   `git commit` or `git push`; the developer does it.

Everything between the gates flows without stopping.

## Agent map

| Phase | Primary | Fallback / escalation |
|-------|---------|----------------------|
| Intake / understand | `code-explorer` | trace existing paths before a fix or refactor |
| Plan | `planner` | — |
| Implement | `tdd-guide` | `java-build-resolver` on build breaks |
| Review | `code-reviewer` | — |
| Docs | `/sync-docs` | — |

## Security-review trigger

Review security inline (or with `security-reviewer` if installed) when the diff
touches: user-input handling, database queries, file-system paths, external API
calls (Telegram/TDLib), intents from other apps, cryptography, or secrets.

## Handoff artifacts

The pipeline carries no hidden state — the planning docs *are* the handoff:

- `task_list` (from Plan) drives the Implement loop.
- Larger work records decisions in `docs/DECISIONS.md`.
- Review findings (CRITICAL / HIGH) must be resolved before Gate 2.

## Verification

- size tier was stated and matched the work
- Gate 1 (plan) and Gate 2 (handoff) were both honored; no commit was made
- `/sync-docs` ran and every listed card was updated
- new / changed behavior has JUnit tests; `./gradlew :app:testDebugUnitTest` is green
