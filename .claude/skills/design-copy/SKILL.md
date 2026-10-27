---
name: design-copy
description: Write or review the interface text of an Android app — button labels, titles, empty states, errors, confirmations, snackbars, notifications, onboarding, contentDescription — for clarity, one vocabulary across the app, tone of voice, Russian grammar (plurals one/few/many, cases, gender), capitalisation and strings.xml hygiene (no hardcoded text, placeholders, plurals, locale folders). Use when asked to write, fix or review texts, wording, translations, error messages, plurals or "how should this button be called".
---

# design-copy

Interface text is the interface. A label that says what happens beats a beautiful button that does not.

## 0. Context

Read `../design/references/project.md` if it exists, then the project's `CLAUDE.md` and design docs: there may be a fixed vocabulary, a tone, forbidden words, ты/вы. They win over this file.

## 1. Inventory

- `res/values*/strings.xml` (all locales), `plurals`, string arrays; Compose `stringResource` calls.
- Hardcoded text: grep `setText("`, `Toast.makeText(`, `Snackbar.make(`, `android:text="` without `@string`, `contentDescription="` literals, `Text("` in Compose.
- Platform strings that leak another language: `android.R.string.ok/cancel/yes/no`.
- Screens: read the texts as they appear (screenshots via [../design/references/evidence.md](../design/references/evidence.md) when possible); context changes meaning.

## 2. Rules

**Say what happens.**
- Buttons: verb + object when ambiguous («Сохранить контакт», «Удалить заметку»); never «ОК» for a consequential action. Dialog buttons repeat the action from the title, not «Да/Нет».
- Titles name the place or the task; links name where they go.

**Errors**: what happened + what to do, in the user's words. No codes, no blame («Вы ввели неверно»), no «Ошибка!» alone. Keep the user's input.

**Empty states**: why it is empty + the next step + an action button. First run is an invitation, not a void.

**Confirmations and undo**: for destructive actions name the object («Удалить «Анна»? Историю общения не вернуть.»); prefer undo over «Вы уверены?» when the action is reversible.

**One vocabulary**: one word per concept across the whole app, including toasts, notifications and `contentDescription`. Build a vocabulary table when you find two words for one thing or one word for two things.

**Tone**: match the product (warm/neutral/playful); never guilt, nag or shame («Вы забыли…», «Опять не написали»); consistent person (ты or вы) everywhere; short sentences; no exclamation marks in errors.

**Russian grammar**
- Plurals only via `<plurals>` with `one`, `few`, `many`, `other`; check 1, 2, 5, 11, 21, 22, 25, 111. Never `count + " дней"` or `if (count == 1)`.
- Names inside sentences break cases («с Ваном»): restructure so the name stands alone («Отметили разговор: Ван»).
- Gender agreement with unknown gender: avoid past-tense verbs about the user or the contact, or use neutral forms («Есть новый контакт» instead of «Ты добавил»).
- Capitalisation: sentence case for buttons, titles and tabs; ALL CAPS only for short overlines if the project uses them; strings that are inserted mid-sentence start lowercase in XML.
- «Ёлочки» for quotes, ё consistently (choose: always or never), non-breaking space (` `) between a number and its unit and after one-letter prepositions in prominent text.

**strings.xml hygiene**
- Placeholders with positions (`%1$s`, `%2$d`) so word order can change; no concatenation.
- `contentDescription` is a real phrase («Позвонить Анне» via a placeholder), not «image»/«button».
- `translatable="false"` for brand names; `tools:ignore` only with a reason.
- Escape apostrophes and quotes correctly; no trailing spaces used as layout.

## 3. Output

- **Writing**: a table `id · where it appears · text (RU) · text (EN if the project is bilingual) · note`, ready to paste into `strings.xml`, plus any new `plurals`.
- **Reviewing**: findings in the review-bar format ([../design/references/review-bar.md](../design/references/review-bar.md)) with the exact replacement text in the Fix column; a vocabulary table if the app needs one.

Edit `strings.xml` only when asked; then follow the project's doc rules for UI changes.
