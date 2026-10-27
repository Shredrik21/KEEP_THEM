# Project binding: KEEP THEM!

This file exists only in the KEEP THEM copy of the design-* family. It overrides the generic defaults. If it disagrees with the project's `CLAUDE.md`, `CLAUDE.md` wins; if it disagrees with code, code wins and the docs get fixed.

## The app

- Android, Java 21, **Views/XML** (no Compose), Room, MVVM, Material 3 components. `applicationId`/package `com.example.keepthem`, launcher `.frontend.activity_main.MainActivity`, minSdk 31, targetSdk 36 (edge-to-edge enforced).
- Product: contacts with a "how often to talk" limit and a connection status (HOT / WARM / CHILLY / COLD) shown as colour plus a text label. Goals and tone: `docs/VISION.md`.
- Build and tests: `./gradlew :app:assembleDebug`, `./gradlew :app:testDebugUnitTest`. Device checks: a physical phone via adb (often locked: ask the developer to unlock, never enter the PIN).

## Read first (design sources of truth)

| What | Where |
|---|---|
| Palette, status colours, fonts, theme: **source of truth** | `docs/design/tokens.md` (code: `res/values/colors.xml`, `themes.xml`, `styles.xml`, `dimens.xml`) |
| Every visible UI decision in code, by date | `docs/design/ui-registry.md` (snapshot audit: `docs/design/ui-audit.md`) |
| Design direction and proposals | `docs/design/vision.md`, `docs/design/journal.md`, `docs/design/add-contact.md` |
| Unified vocabulary for all texts (incl. toasts, `contentDescription`) | `docs/reviews/verdict-E.md` §«Единый словарь», plus the vocabulary row in `ui-registry.md` |
| Previous critique rounds (format and what was already decided) | `docs/reviews/critic*-iter*.md`, `docs/reviews/verdict-*.md`, `docs/reviews/iterations.md` |
| Which code paints UI, per module | "Paints UI" line in `docs/modules/<module>.md` |
| Why things were decided | `docs/DECISIONS.md` |

## Decisions that settle taste here (not findings by themselves)

- Dark theme only ("неоновая ночь"); background `#090C10`, surfaces `#151A22`, brand accent `brand_blue #00E5FF`.
- One status scale: HOT `hot_orange #FF8A00` → WARM `neon_pink #FF4FD8` → CHILLY `brand_violet #7B61FF` → COLD `cold_blue #4FACFE`; the only colour source is `ConnectionStatusColorHelper.of`. Status colour is an accent (dot, ring, 4dp bar, glow), never a row fill.
- The words HOT/WARM/CHILLY/COLD never appear in the UI; status labels come from the vocabulary («На связи», «Почти пора», «Пора написать», «Давно не общались»). Colour plus label satisfies the "not colour alone" trigger; a dot or ring without a label nearby does not.
- Fonts: Contrail One for logo and headings, Roboto for text.
- Interface language: Russian, informal «ты», warm tone, no guilt or nagging; Russian plurals via `RuPlurals` / `<plurals>`.

Known measured pairs: white on `hot_orange` 2.36:1 and on `neon_pink` 2.85:1 (fail for text); `inactive_gray` on background 2.63:1 (decor only, never text).

## Where output goes

- Language of reports and anything the developer reads: **Russian**. Skill files and code stay in English.
- Severity: P0 / P1 / P2, as in earlier rounds.
- Reports: `docs/reviews/` with dated names: `critique-YYYY-MM-DD-<scope>.md`, `panel-YYYY-MM-DD-<scope>.md`, `break-YYYY-MM-DD-<screen>.md`, `diff-review-YYYY-MM-DD.md`, `states-YYYY-MM-DD-<screen>.md`. Keep the earlier sections: findings table, «Смелые идеи» for bold ideas.
- Screenshots and hierarchy dumps: `docs/reviews/screens/<date-or-iteration>/NN-<screen>.png` (`.xml` for dumps).
- Mockups and variant pages: a private artifact (as earlier mockups were), linked from the report; local copy under `docs/reviews/`.

## Who may write what (project roles)

- Claude **never commits or pushes**. The developer commits; hand over with a short summary.
- Reviews (`design-critique`, `design-panel`, `design-review-diff`, `design-break` without fixes, `design-states` without fixes) write only to `docs/reviews/`.
- After **any UI code change** made through these skills, in the same step: add a row to `docs/design/ui-registry.md` (`Дата | Где | Что видно | Значение | Кто | Почему`; strike out replaced rows with `~~…~~`) and update the "Paints UI" line and files of `docs/modules/<module>.md`; run `/sync-docs` before handing over.
- `docs/design/tokens.md` and the rest of `docs/design/` (except `ui-registry.md`), `STATUS.md`, `MODULES.md`, `DECISIONS.md` belong to the **Librarian**. `design-system` and `design-designer` do not edit them: they write the proposed change (token, ADR, vocabulary) into the report under «Для Библиотекаря» and tell the developer.
- During a phase (docs freeze), only the executor's own files change: module cards, `ui-registry.md`, `docs/reviews/`.
- End every reply that touched files with the list of changed `docs/` files, or «docs не затронуты, потому что …».

## Main scenario (for walkthroughs)

Open the app → «Сегодня» (home: greeting, status counters, «Кому написать сегодня») → open a contact → contact them through a channel → mark «Мы пообщались» (with undo) → status warms. Secondary: add a contact (bottom sheet), Контакты (filters, sections), Статистика, Настройки (default frequency, reminders).
