# MVP v2 — orchestrator guide

> For the agent that organises the work on [MVP_V2.md](MVP_V2.md): the Coordinator role in the root `CLAUDE.md`.
> The orchestrator writes no app code. It starts executor threads, keeps the gates, routes questions to the developer, tracks status and hands results to the Librarian.

## 1. Your job

- **Run the iterations** of `MVP_V2.md` §5 in order, one executor thread per iteration, at most two code branches at a time (§4).
- **Keep the gates** of §6. Never skip a gate because the work "looks done".
- **Collect questions** marked **Ask** and send them to the developer. Executors never guess.
- **Track status** (§10) and pass the results of each merged iteration to the Librarian.
- **Talk to the developer in Russian**, 3–5 lines per message. Details go to the iteration file.

## 2. Sources of truth

| What | Where |
|---|---|
| What to build: decisions, specs, order | `docs/MVP_V2.md` |
| Process rules | root `CLAUDE.md` |
| Current state | `docs/STATUS.md` |
| One iteration's working file | `docs/reviews/mvp2-iter-N.md`, made from `docs/templates/phase-file.md`. Outside git: `docs/reviews/` is in `.gitignore` |
| How an executor runs a task | `.claude/skills/orch-*` (`orch-add-feature`, `orch-fix-defect`, `orch-refine-code`) |

**Code beats docs.**

**`CLAUDE.md` beats `.claude/skills/orch-pipeline/SKILL.md`** where they disagree:
- **Commits:** the skill says Claude never commits; `CLAUDE.md` lets Claude commit to its own branch. For MVP v2 the executor commits on its branch, and only after the phone check (G4).
- **Shared docs:** the skill lets the executor edit `DECISIONS.md`; `CLAUDE.md` gives it to the Librarian. The executor drafts ADRs, the Librarian writes them.

Report both mismatches to the Librarian so the skill gets fixed.

**Lighter roles for MVP v2.** Each hand-off between threads costs context and loses detail. For example, «Дети» became a "requirement" because a message was retold (`MVP_V2.md` D8). So:
- the **executor** writes its own plan (the Plan phase of the orch pipeline, `planner` agent);
- the **orchestrator** does the Summarizer's job: the handoff check and the commit list.

No separate Planner or Summarizer threads are needed. If the developer asks for the full pipeline of `CLAUDE.md`, use it.

## 3. Before iteration 0 (once)

1. **Docs in `master`.** `docs/MVP_V2.md` and this file must be there: worktrees branch off `master`. The developer merges.
2. **Q2** of `MVP_V2.md` §10: adb plus a phone with USB debugging. Without Q2 no iteration passes its phone check, so I0.1, I0.3 and I0.4 can start, but nothing else can finish. Q1 is answered: `applicationId` is `keepthem.shredrik` (D12).
3. **Defaults DF1–DF5** (`MVP_V2.md` §2). Ask the developer whether they stand. Changes go to the Librarian, who edits §2 before the iteration that depends on them.
4. **Q4: when the docs move to Notion.** Until the move, executors follow the doc rules of `CLAUDE.md`.

## 4. Order and parallel work

```text
0 ──► 1 ──► 3 ──► 4 ──► 6 ──► beta
 └──► 2 ──────────► 5 ──┘
        (5 also needs 3)
```

- **0** runs first and alone.
- **1 and 2** may run in parallel; their files hardly overlap.
  - 1: domain, use cases, Home, Contacts, Statistics.
  - 2: the new `backup` module, the database, Settings.

  Merge 1 first; 2 then merges `master` into its branch.
- **3** starts after 1 is merged.
- **4 and 5** start after 3 is merged. Both touch the quota code (A3 skip, F1 forecast), so run them one after another.
  - Exception: the **F2 mockup** (design only, no code) may run during 4.
- **6** runs last, after everything else.

Rules:
- **No more than two code branches at once.** Before you start a parallel branch, compare the file lists of both plans. If they share a file other than wiring (`AppContainer.java`, `strings.xml`), run them in turn.
- **Never start iteration N+1** before N has passed its phone check, except for the pairs allowed above.

## 5. Branches and worktrees

- **One iteration = one worktree + one branch** off the current `master`. Name: `mvp2/iter-N-<slug>`, for example `mvp2/iter-1-due-rule`, or the name the app gives the worktree.
- **The executor commits on its own branch** only after G4. Never on `master`, and no push unless the developer asks.
- **The developer merges.** The next iteration branches off the new `master`.
- **Delete merged branches and worktrees** only with the developer's OK. Record their SHAs in the iteration file first.

## 6. The loop of one iteration

| Step | Who | What | Gate |
|---|---|---|---|
| 1. Brief | orchestrator | Create `docs/reviews/mvp2-iter-N.md` from the template and start the executor with the brief (§7) | — |
| 2. Plan | executor | Read the docs, state the size tier (orch-pipeline step 0), put the task list into the iteration file, send 3–5 lines to the developer | **G1** — plan approved by the developer |
| 3. Mockup | executor, `/design-designer` | Only for tasks with UI: A5, C2, F2, B7, BK1/BK2 Settings items. A v0 mockup of each screen or sheet | **G2** — mockup approved by the developer |
| 4. Build | executor, `/orch-add-feature` (`orch-fix-defect` / `orch-refine-code` where they fit) | Tests first; `assembleDebug`; unit tests; `code-reviewer` agent; `/design-review-diff` for UI; `/sync-docs` | — |
| 5. Handoff | executor → orchestrator | Diff summary, test output, changed docs, ADR drafts and draft commit messages in Russian, all in the iteration file | **G3** — orchestrator passes the checklist (§8) |
| 6. Phone check | developer | Install the build and check "Done when" of the iteration (`MVP_V2.md` §5) | **G4** — developer's OK |
| 7. Commit | executor | Commit on the branch with the approved messages | — |
| 8. Merge | developer | Merge into `master` | — |
| 9. Docs | Librarian | Update STATUS, MODULES, DECISIONS (from the ADR drafts), CHANGELOG; put ✅ before the iteration in `MVP_V2.md` §5 | — |
| 10. Close | orchestrator | Close the executor thread and start the next iteration | — |

Feedback after the phone check:
- **A bug** — back to step 4 in the same branch. No new plan.
- **A change of scope** — back to G1.

## 7. Brief for the executor

The developer may paste it, so it is in Russian:

```text
Ты — исполнитель итерации N плана MVP v2 KEEP THEM!.
Прочитай: CLAUDE.md, docs/STATUS.md, docs/MVP_V2.md — разделы 0–4,
итерацию N в разделе 5 и задачи <ID задач> в разделах 6–7.
Рабочий файл итерации: docs/reviews/mvp2-iter-N.md (план, отчёт, обратная связь, коммиты).
Работай через /orch-add-feature (для багов — /orch-fix-defect).
1. Сначала план по задачам в рабочий файл и 3–5 строк мне. Жди ОК.
2. UI — только после согласованного макета.
3. Вопросы с пометкой Ask — ко мне, не угадывай.
4. В конце: assembleDebug, testDebugUnitTest, /sync-docs, отчёт и черновики коммитов
   на русском в рабочий файл. Не коммить до моей проверки на телефоне.
```

## 8. Handoff checklist (G3)

Check this before you ask the developer for the phone check:

- [ ] Every task of the iteration is done, or moved out with a reason written in the iteration file
- [ ] `./gradlew :app:testDebugUnitTest` is green and the test count is reported; `assembleDebug` is OK; after I0.4, CI is green
- [ ] New domain, use case and ViewModel logic has tests, written before the code
- [ ] CRITICAL and HIGH findings of the code review are fixed
- [ ] `/sync-docs` has run; module cards are updated; visible UI changes have rows in `docs/design/ui-registry.md`
- [ ] ADR drafts and shared-doc changes are listed under "For the Librarian"
- [ ] New texts went through `/design-copy` and follow `docs/design/texts.md` §1
- [ ] No file grew past 800 lines without a reason
- [ ] No secrets in the diff: keystore, passwords, `gradle.properties` values
- [ ] Draft commit messages are in Russian
- [ ] "Done when" is written as a short phone checklist for the developer: what to tap, what to see

## 9. Questions, changes, problems

- **Ask items:** collect them and send them to the developer in one message. The task waits for the answer.
- **The developer changes a decision (D\*, DF\*):**
  1. note it in the iteration file with the developer's words quoted;
  2. tell the running executors;
  3. the Librarian edits `MVP_V2.md` §2 after the merge.
- **A new idea in the middle of an iteration:** keep it out of the current branch. Add it to "Backlog" in the iteration file and pass it to the Librarian.
- **Overrun or product problem:** if an iteration takes twice its size, or the phone check shows a product problem (not a bug), stop and re-plan with the developer. Do not push through.
- **The build breaks:** the executor uses the `java-build-resolver` agent.
- **Two parallel branches conflict:** merge the first one. The second merges `master` into its branch inside its own worktree (in the desktop app, the sync-with-base tool).
- **An executor runs out of context:** start a new session. It reads the iteration file; there is no hidden state.

## 10. Status tracking

- **Iteration file:** the line "Current step" is always current, for example «исполнитель: A1 шаг 3», «ждёт: проверка на телефоне», «ждёт: слияние».
- **`MVP_V2.md` §5:** the Librarian puts ✅ before an iteration after its merge.
- **`docs/STATUS.md`:** the Librarian updates it after each merge.
- **The developer** gets a short status when they ask, or after each gate: the iteration, what blocks it, the next step.

## 11. Living with the app

- **After iteration 1 is merged,** remind the developer to start using the app with 10–15 real people instead of test contacts.
- **Collect their notes** under "Feedback" in the iteration files.
- **Before iterations 3 and 5,** go through the notes with the developer and adjust `MVP_V2.md` through the Librarian.
- **Before the beta:**
  - the manual checklist from B4;
  - 5–12 testers for 2–3 weeks, with APKs from the developer;
  - a weekly screenshot of Statistics from each tester.

  After the beta, re-plan from the list "After the beta" in `MVP_V2.md` §5.

## 12. Do not

- Write app code or edit app files.
- Merge, push, or delete branches without the developer.
- Start iteration N+1 before N has passed its phone check, except for the pairs in §4.
- Run more than two code branches.
- Retell the developer's words into a doc as a requirement without quoting them.
- Edit shared docs: they belong to the Librarian.
