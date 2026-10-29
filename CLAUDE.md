# KEEP THEM! — instructions for Claude

Android app (Java 21, Views, Room): contacts with a day limit and a connection status HOT/WARM/CHILLY/COLD. Goal: MVP through phases 0–10.

## Rules
- *Claude commits only to separate branches: each thread works in its own git worktree on its own branch off master, never commits directly to master. Claude pushes a branch only when the developer asks for it; merging into master is the developer’s call..
- Talk to the developer in Russian. Commit messages are in Russian.
- Document language: files read mostly by agents are in English (`CLAUDE.md`, `MODULES.md`, `modules/`, `ARCHITECTURE.md`, `DATA_MODEL.md`, `LIBRARIES.md`, `DECISIONS.md`, `DESIGN_SKILLS.md`, `phases/phase-N.md`, `templates/`). Files the developer reads stay in Russian: `STATUS.md`, `CHANGELOG.md`, `VISION.md`, `docs/README.md`, `docs/design/`. A new document follows the same split.
- Module descriptions live only in `docs/modules/<module>.md`. Do not create nested `CLAUDE.md` files in packages (ADR-8).

## Where things are and when to read them
| Need to understand | Read |
|---|---|
| Current phase, what is broken, next step | `docs/STATUS.md` (already in context) |
| Tasks of a phase | `docs/phases/phase-N.md` |
| Which modules exist, status, tests, dependencies | `docs/MODULES.md` |
| Module details: packages, files, problems, plans | `docs/modules/<module>.md` |
| Layers, dependency rules, module graph | `docs/ARCHITECTURE.md` |
| DB tables and migrations | `docs/DATA_MODEL.md` |
| Why it was decided this way | `docs/DECISIONS.md` |
| External libraries | `docs/LIBRARIES.md` |
| MVP goals | `docs/VISION.md` |
| Design: palette, layout, animations | `docs/design/README.md`; status colours — `docs/design/tokens.md` |
| Where Java code paints UI (status colours, gradients, visibility) | `docs/design/ui-audit.md` (snapshot 2026-10-23), then `docs/design/ui-registry.md` for later changes |
| Which `/design-*` skill to use for UI work, and how | `docs/DESIGN_SKILLS.md` |
| Index of all docs | `docs/README.md` |

`docs/ROADMAP.md` and `docs/plan-overview.html` are history, not for work: the current plan is in `docs/phases/`.

## Working with the specification
Start: STATUS → `phases/phase-N.md` → cards of affected modules. Open code only for the module you work on.
Before editing, check the card against the code. Docs disagree with code → code wins, fix the docs.
**Right after a code change, in the same step** (also outside phases: bug fix, one-off edit):

| Changed | Update |
|---|---|
| files of a package | `docs/modules/<module>.md` (and the "Verified against code" line) |
| status, dependencies, tests of a module | its row in `docs/MODULES.md` |
| new / deleted package | `MODULES.md` + a card from `docs/templates/module.md` |
| Entity, Dao, `@Database` | `docs/DATA_MODEL.md` |
| `build.gradle`, `libs.versions.toml` | `docs/LIBRARIES.md` |
| layers, navigation, DI | `docs/ARCHITECTURE.md` |
| choice between alternatives | `docs/DECISIONS.md` (ADR) |
| UI: colours, fonts, animations, layouts, painting Views in code | `docs/design/ui-registry.md` (row: date, where, what is visible, value, who, why) and the "Paints UI" line of the module card |

End of phase: DoD from the phase card; the Librarian updates STATUS (phase + journal) and "Phase results".
End of reply: list of changed `docs/` files, or «docs не затронуты, потому что …».

## Status legend
| Icon | Phase / task | Module |
|---|---|---|
| ⬜ | not started | does not exist or stub |
| 🟡 | in progress | partly works |
| ✅ | done (DoD met) | works, covered by tests |
| ⛔ | blocked | broken / does not build |
| ⏸ | postponed | disabled (code commented out) |

## Pipeline and docs check
Phase cards are run with `/orch-*` commands (skills in `.claude/skills/`, agents in `.claude/agents/`). If a command is unavailable, work by the card's "Scope" and DoD by hand and tell the developer.
UI work (critique, critic panel, redesign, motion, tokens, copy) goes through the `/design-*` skills; the project binding is `.claude/skills/design/references/project.md`, usage guide: `docs/DESIGN_SKILLS.md`.
`/sync-docs` compares uncommitted changes with the cards and fixes them (`--check` only lists). Run it after code changes, as the first DoD item, and before handing work over for commit.

## Roles and document ownership
| Role | Does | Writes |
|---|---|---|
| **Coordinator** (project chat) | takes the developer's tasks, starts threads, forwards results | — |
| **Planner** | reads the spec, writes the phase plan to the developer in chat | nothing in `docs/` |
| **Phase executor** (on the PC) | code from the approved plan | code, `docs/modules/*.md`, `docs/design/ui-registry.md`, `docs/reviews/` |
| **Summarizer** | summary of the diff, small feedback to the executor | — |
| **Librarian** | puts the results of all threads into the shared documents | `CLAUDE.md`, `docs/README.md`, `STATUS.md`, `CHANGELOG.md`, `MODULES.md`, `DECISIONS.md`, `ARCHITECTURE.md`, `DATA_MODEL.md`, `LIBRARIES.md`, `VISION.md`, phase cards `phases/phase-N.md`, `templates/`, `docs/design/` (except ui-registry) |

**Only the Librarian writes the shared documents.** Other threads send it their results (report, decision, summary) instead of editing the files. Re-read a file before writing it.

## Phase pipeline (threads)
1. **Planner** writes the phase plan to the developer in chat. After approval the coordinator puts it into the phase file and starts the executor. Briefs `phase-N-brief.md` are no longer part of the spec (old ones stay in `docs/phases/` for now).
2. **Executor** (on the PC) does the phase, writes the diff to `docs/reviews/phase-N.diff` and draft commit messages in Russian to the phase file, reports in 3–5 lines and waits.
3. **Design.** The Designer thread is paused (2026-10-23); the Librarian keeps `docs/design/` (tokens, journal, vision) from phase results. UI tasks are checked against `tokens.md`; the executor records every visible UI decision in `ui-registry.md` in the same step. A style question goes to the developer. Design decisions that change the phase plan go to the Planner.
4. **Summarizer** summarises the diff and passes the developer's small feedback to the executor. Approves the phase only after the developer has checked it by hand on the phone.
5. After the developer approves, the **Summarizer** gives the developer the list of changed files and the commit description(s).
6. The developer commits. The coordinator closes the executor thread. After the commit the Planner checks the DoD and sends the results to the Librarian; the **Librarian** updates STATUS, "Phase results", MODULES and the other shared documents. Then the Planner prepares the next phase.

**Phase file.** Each phase has one working file `docs/reviews/phase-N.md` (outside git, template `docs/templates/phase-file.md`): plan, current step, feedback, commits. All threads read it and append to it; the coordinator only wakes the executor instead of retelling. The executor writes the developer 3–5 lines; details go to the phase file.

**Paths.** In messages, link files by their path on the PC (`docs/...`), never by cloud copies, so there is one version of each file.

**Docs freeze during a phase.** From the executor's start until the developer commits the phase, the Librarian does not write to `docs/` or `CLAUDE.md`: it queues its edits and apply them right after the commit. The executor keeps updating its own files (module cards, `ui-registry.md`, `docs/reviews/`) as part of the phase.

## Build and check
```
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```
On-device tests: a physical phone via adb.

@docs/STATUS.md
