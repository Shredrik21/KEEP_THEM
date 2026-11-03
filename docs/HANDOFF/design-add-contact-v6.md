# Handoff: design/add-contact-v6

- **Branch:** `design/add-contact-v6` (worktree `.worktrees/add-contact-v6`), from master `433e265`.
- **Code commit:** `01f178a` «Шторка «Новый контакт» по макету v6». Docs go in the next commit on the same branch.
- **Not in master:** the whole branch. Not pushed.

## What changed
- Add sheet rebuilt after `docs/design/mockups/add-contact-v6.html`: name ring, duplicate warning, phone book pick, term plate with segment and 2–90 ruler, inline channel tiles (Телефон · Telegram · Другое → ВКонтакте), inline notes with reminder, «Добавить» with ring pulse and snackbar «<Имя> в контактах · Открыть».
- «Последний разговор» removed: saves with `CreateContactUseCase.LAST_TALK_UNKNOWN` — countdown and closed ring from today, no invented talk in history.
- `CreateContactUseCase.Listener` got a default `onCreated(UUID)`; `NoteSheet.pickDateAndTime` is public.
- «Изменить контакт»: labels «Имя», «Напомнить, если не общались».
- Tests: `ReminderTermTest`, `DuplicateNameTest`, updated `ThresholdPresetTest`, new case in `CreateContactAtomicTest`. `:app:testDebugUnitTest` 202 green, `:app:assembleDebug` OK (2026-11-03).

## Docs touched
- `docs/modules/screen-add-contact.md` (rewritten in the new frontmatter format).
- `docs/design/ui-registry.md` (two rows 2026-11-03).
- `docs/HANDOFF/design-add-contact-v6.md` (this file).

## For the Librarian (not edited here)
- `docs/MODULES.md`, row `frontend/activity_add_contact`: tests now `ReminderTermTest`, `DuplicateNameTest`, `ThresholdPresetTest` + `CreateContact*Test`; depends also on contact_detail (`NoteSheet`, `ContactDetailFragment.args`), backend (`AppSettings`).
- `docs/design/tokens.md`: candidate colours `name_hint`, `segment_thumb`, `hot_orange_10/35/50/55`, `danger_8` (`values/colors_add_contact.xml`).
- `docs/STATUS.md` backlog row «Рефакторинг add_contact_fragment» — done in this branch once checked on the phone.

## Not done
- APK not installed: on 2026-11-03 `adb devices` showed no phone. TODO: `adb install -r app/build/outputs/apk/debug/app-debug.apk` and a manual check of all states.
- Not checked on a device: animations, glows (elevation shadows may look like drop shadows, not a halo), keyboard behaviour, phone book pick, snackbar «Открыть».
- No screenshots (not asked for).
