# /design-* skills: how to use them

> 11 skills for improving the UI, in `.claude/skills/design*` (an identical copy without `project.md` lives in `~/.claude/skills/`). Created 2026-10-26.
> Skill files and this guide are in English; reports for the developer are in Russian.

## Which skill for which job

| Job | Invoke | Edits code? |
|---|---|---|
| Unsure where to start | `/design <request>` | no; names the skill(s) and the order |
| Honest review of a screen or flow | `/design-critique <screen>` | no |
| Several expert opinions, a big decision, whole-app review | `/design-panel <screen or flow>` | no |
| Review UI changes before the developer commits | `/design-review-diff` | no |
| Find where a screen breaks on awkward data | `/design-break <screen>` | only on "fix N" |
| Check empty / loading / error and other states | `/design-states <screen>` | only on "fix N" |
| Design a new screen or redesign one | `/design-designer <task>` | yes, after two approvals |
| Show 2–4 genuinely different options and pick one | `/design-variants <decision>` | yes |
| Add or review animation | `/design-motion <what>` | yes / review |
| Colours, contrast, fonts, spacing, tokens | `/design-system` | yes / audit |
| Interface text, plurals, vocabulary, errors | `/design-copy <screen or strings>` | yes / review |

Skills also trigger from the request's meaning. `/design-panel` and `/design-variants` run only on explicit invocation (costly).

Name screens as the app does: «Сегодня» (home), «Контакты», contact detail, «Новый контакт» sheet, «Статистика», «Настройки». Without a scope, `/design-critique` takes the main scenario.

## Preconditions

- **Phone**: connected via USB and **unlocked** → skills take screenshots (`adb exec-out screencap`) and hierarchy dumps (`uiautomator dump`). Locked or absent → work from code and mark visual findings «не проверено визуально». Never enter the PIN; ask the developer to unlock.
- **Fresh build installed** when checking recent changes: `./gradlew :app:installDebug`.
- **Device settings** (font 200%, narrow screen, animations off, ×5 slow motion) change only after the developer's explicit yes and are restored in the same run.

## Typical pipelines

**Improve one screen**: `/design-critique <screen>` → developer picks fixes ("исправь 1, 3") → `/design-break <screen>` → `/design-review-diff` → developer commits.

**Whole-app review (the former «консилиум»)**: `/design-panel главный сценарий`. Options:
- `quick` — 3 critics (accessibility, layout & platform, worst-case user);
- `+newcomer` — adds a first-time-user critic;
- `only <critic,...>` — e.g. `only type-copy,colour-brand`.
The chair alone uses the device and writes one evidence brief; critics run in parallel without seeing each other; the chair re-checks every P0 against code and screenshot, merges into one table and puts critic disagreements under «Решения для тебя».

**New screen / redesign**: `/design-designer <task>` → Design Read (job, entry point, 5 dials) → **approval 1**: declared tokens and components → v0 (360×800 mockup artifact or first layout on the phone) → **approval 2** → build with all states → device check and self-score on 5 axes. Uncertain direction → `/design-variants`.

**Texts**: `/design-copy <screen>` checks against the vocabulary in `docs/reviews/verdict-E.md`, Russian plurals (1 день / 2 дня / 5 дней / 21 день), cases with names, «ты», hardcoded strings; gives ready `strings.xml` replacements.

**Colour and contrast**: `/design-system` audits tokens and code that paints outside `docs/design/tokens.md`. Contrast is computed:
```bash
node .claude/skills/design-system/scripts/contrast.js app/src/main/res/values/colors.xml --fg primary_text,secondary_text --bg background
```

## Report format

| Level | Meaning |
|---|---|
| **P0** | breaks the main scenario, hides content or a control, misleads. Always P0 (escalation triggers): no accessible name, touch target < 48dp, text clipped at large font, failing contrast, meaning by colour alone, destructive action without confirm/undo, hardcoded string or wrong plural, content under system bars |
| **P1** | clearly gets in the way |
| **P2** | polish |

Sections: findings table (where · what is wrong · fix · evidence), coverage per domain, «Что уже хорошо», «Смелые идеи» (≤ 3), verdict **Block / Approve with fixes / Approve**. Max 15 findings; one root cause = one row. Reviews are read-only until the developer says "исправь всё" / "исправь 1, 3".

## Where output goes

| What | Where |
|---|---|
| Reports | `docs/reviews/critique-YYYY-MM-DD-<screen>.md`, `panel-…`, `break-…`, `diff-review-…`, `states-…` |
| Screenshots and dumps | `docs/reviews/screens/<date-or-iteration>/NN-<screen>.png` / `.xml` |
| Mockups and variants | private artifact, linked from the report |
| UI code change | same step: row in `docs/design/ui-registry.md` + "Paints UI" line of `docs/modules/<module>.md`, then `/sync-docs` |
| Proposed token / vocabulary / ADR change | «Для Библиотекаря» section of the report; skills never edit `tokens.md` or other shared docs |

Claude never commits; the developer does.

## Changing the skills

- Shared rules: `.claude/skills/design/references/review-bar.md` (levels, P0 triggers, table format), `evidence.md` (adb), `android-baseline.md` (platform numbers). Critic roles: `.claude/skills/design-panel/critics/`.
- Everything specific to KEEP THEM (token locations, report paths, decisions that are not findings, roles): only `.claude/skills/design/references/project.md`.
- Keep both copies in sync: edit `~/.claude/skills/` first, copy into the project; `diff -rq ~/.claude/skills/design .claude/skills/design` must show only `project.md`.

## Sources

Android (Views/XML and Compose) adaptation of MIT-licensed skill sets: Jakub Krehel (interface review), Emil Kowalski (worst-case data, motion), Owl-Listener (narrow critics), tastemaker (computed contrast), garden-skills (designer workflow). Details: `.claude/skills/design/references/sources.md`.
