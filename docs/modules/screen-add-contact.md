---
module: frontend/activity_add_contact
status: in-progress
branch: design/add-contact-v6
verified_at: 01f178a
updated: 2026-11-03
---

# frontend/activity_add_contact — add contact sheet

## Назначение
Bottom sheet "Новый контакт" over the blurred Home, after mockup v6 (`docs/design/mockups/add-contact-v6.html`): name, reminder term, channels, notes in one sheet above the keyboard.

## Реализовано
Checked by `./gradlew :app:testDebugUnitTest` (202 green) and `:app:assembleDebug` at `01f178a`; the UI below compiles but is **not yet seen on a phone**.
- Logic covered by JUnit: `ThresholdPreset` (WEEK 7, TWO_WEEKS 14, MONTH 30; `ThresholdPresetTest`), `ReminderTerm` (sheet opens on the Settings default: its preset, else an own term; ruler clamp 2–90; `ReminderTermTest`, incl. plural forms via `RuPlurals.formIndex`), `DuplicateName` (same trimmed name, any case; `DuplicateNameTest`), `CreateContactUseCase.Listener#onCreated(UUID)` passes the new id (`CreateContactAtomicTest`).
- Files (built, not checked by hand):
  - `AddContactFragment` — sheet; IME done = «Добавить»; duplicate line from `ContactRepository.observeAll()`; «Из телефонной книги» via `ACTION_PICK` on `Phone.CONTENT_URI` (no `READ_CONTACTS`); saves with `CreateContactUseCase.LAST_TALK_UNKNOWN` (lastInteraction = now, so the ring is closed today, but no invented talk in history); ring pulse → dismiss after ≥450 ms → snackbar «<Имя> в контактах · Открыть» (`action_pager_to_contactDetail`); state in `onSaveInstanceState`.
  - `NameRingView` — 64dp ring in an 80dp view: dashed border_strong + grey «?»; hot_orange arc closes in 450 ms with blur glow, initial turns white; `pulse()` 1 → 1.12 → 1, 700 ms.
  - `TermPanel` + `DaysRulerView` — value button, drawer (Reveal 280 ms), segment with sliding thumb (250 ms), preset closes the drawer after 220 ms; timer: Exo 2 34sp number + «дней без связи», ruler 2–90 with ticks, hot → pink fill, white thumb with hot rim and glow, haptic tick, TalkBack ±1.
  - `ChannelTiles` — Телефон · Telegram · Другое; inline field under the row (channel-colour frame, hints, phone keyboard), «Готово»/IME done; filled tile: channel colour, coloured shadow, corner dot; «Другое» → «ЕЩЁ СПОСОБЫ СВЯЗИ» → ВКонтакте replaces «Другое».
  - `FormNotes` — «Заметка» → field + «Напомнить» (`NoteSheet.pickDateAndTime`, long press clears) + «Готово»; 2-line cards with the reminder date; tap edits, emptied note is removed.
  - `Reveal` — height animation of panels.
  - Resources: `fragment_add_contact.xml`, `item_add_contact_channel.xml`, `strings_add_contact.xml`, `colors_add_contact.xml`, `styles_add_contact.xml`, `ids_add_contact.xml`, `drawable/add_contact_*`, `ic_phone_book`, `ic_timer`, `ic_chevron_down`, `ic_note_add`.
- «Изменить контакт» (`sheet_edit_contact.xml`, `detail_field_*`): labels «Имя», «Напомнить, если не общались», «Раз в» removed.
- Removed strings: «Кто это?», «Имя или как ты зовёшь», «Хочу общаться», «Раз в …» chips, «Свой ритм», «Напомню через N дней тишины», «Последний разговор» chips, «+ Добавить заметку», «Связать с: …», «Контакт добавлен».

## Не реализовано / планы
- Not seen on a phone: every animation, glow, keyboard behaviour (sheet above the keyboard, focus at open), phone book pick, snackbar «Открыть». APK was not installed on 2026-11-03: `adb devices` listed no phone.
- TODO: check that the pink shadow of «Добавить» and the coloured tile shadows read as a glow (elevation shadows fall down, not around).
- TODO: no form ViewModel; the use case is called from the fragment.
- UNKNOWN: whether the sheet's scroll keeps the open field visible above the keyboard on small screens.

## Публичные интерфейсы
- `nav_graph.xml` dialog destination `addContact` (action `action_pager_to_addContact` from Home and Contacts).
- Uses `CreateContactUseCase.execute(name, days, LAST_TALK_UNKNOWN, handles, notes, listener)`, `Listener#onCreated(UUID)` (new default method), `NoteSheet.pickDateAndTime` (made public), `ContactDetailFragment.args`, `AppSettings.getDefaultThresholdDays`.

## Открытые вопросы
- Removing a note reminder is a long press on «Напомнить» — not in the mockup; is that fine?
- «Другое» lists only ВКонтакте; once picked there is no «Другое» left. Enough for MVP?
