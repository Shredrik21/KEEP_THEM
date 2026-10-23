---
description: Compare uncommitted changes with the KEEP_THEM specification and update the module cards and docs that drifted. Run after every code change, as the first DoD item of a phase, and before the developer commits.
argument-hint: "[--check] (list only, do not edit)"
---

# Sync Docs

Keep `docs/` in step with the code. Adapted from ECC `/update-docs` for the
KEEP_THEM layout. Never commit or push.

## Step 1: Collect changed files

```bash
git status --porcelain
```

Include staged, unstaged, renamed and untracked files. Ignore `docs/` itself and
`.claude/`.

## Step 2: Map files to docs

Package root: `app/src/main/java/com/example/keepthem/`.

1. Read the table in `docs/MODULES.md`. Its column "Модуль (пакет)" lists the
   package(s) of each module, the column "Детали" links its card in
   `docs/modules/`. Map every changed Java file to the module whose package is
   the longest prefix of the file path.
2. Map non-Java files:

| Changed | Doc to update |
|---|---|
| `@Entity`, `@Dao`, `@Database`, migrations | `docs/DATA_MODEL.md` |
| `build.gradle*`, `gradle/libs.versions.toml`, wrapper | `docs/LIBRARIES.md` |
| layers, navigation, DI (`AppContainer`, ViewModel wiring) | `docs/ARCHITECTURE.md` |
| `res/layout/*.xml` | card of the screen that inflates it |
| `AndroidManifest.xml` | `docs/modules/app.md` and affected screen cards |

3. A Java file under a package that is not in `MODULES.md` → new module: add a
   row to `MODULES.md` and a card in the format of the existing cards in
   `docs/modules/` (`docs/templates/module-CLAUDE.md` belongs to the old nested
   CLAUDE.md scheme; use `docs/templates/module.md` once it exists). A package that no longer
   exists → move its row to the "Удалённые" section.

## Step 3: Report

Print one table: changed file → card/doc → what to check (files list, public API,
dependencies, problems, status). If `--check` was passed, stop here.

## Step 4: Update

For each card in the report:

1. Open the card and the changed code. If they disagree, the code wins.
2. Update only the fields that drifted: files, public API, "Зависит от",
   problems (reference `Class.method`, not line numbers), plans.
3. Add or update the last line of the card: `Сверено с кодом: <YYYY-MM-DD>, фаза <N>`.
4. Module status lives only in `docs/MODULES.md`: update the row there, not in
   the card.

## Step 5: Summary

End with the list of `docs/` files changed, or "docs не затронуты, потому что …".
Do not edit `docs/STATUS.md` here unless a blocker in "Сейчас сломано" was fixed
or appeared; the phase journal is updated at the end of the phase.
