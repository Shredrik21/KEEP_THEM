# MVP v2 — instructions for AI agents

> Source: product review of 2026-11-03 (session `keep-them-product-review`), agreed with the developer in chat.
> Code references are for `master` at `ef913c9`. Line numbers drift; if a line does not match, search by name.
> `<pkg>` means `app/src/main/java/com/example/keepthem/`.

## 0. How to use this document

- **The orchestrator** (Coordinator) starts the iterations, keeps the gates and tracks status by [MVP_V2_ORCHESTRATOR.md](MVP_V2_ORCHESTRATOR.md). This file is for the executors.
- **One iteration (section 5) is one task for one agent thread**, in its own git worktree and branch off `master` (root `CLAUDE.md`). Do not mix iterations in one branch.
- **Read in this order:**
  1. root `CLAUDE.md`;
  2. `docs/STATUS.md`;
  3. sections 1–4 of this file;
  4. your iteration in section 5, then the specs of its tasks in sections 6–7;
  5. the cards in `docs/modules/` of the modules you touch;
  6. the code.
- **Code is the source of truth.** If this file disagrees with the code, do the task in its spirit and report the mismatch.
- **Task IDs** (A1, BK2, …) go into plans, reports and commit messages.
- **Stop and ask the developer, in Russian,** when a task says **Ask**, or when you would have to go against a decision in section 2.

## 1. The product in one paragraph

KEEP THEM! helps you keep in touch with close people: "a reminder, but something more" (developer).

- Each contact has a rhythm: how many days may pass between talks.
- A ring closes when you talk and opens with silence.
- Home shows a small daily quota of people to talk to today, and the day can be closed.
- A talk is logged with a button or by holding a finger on the ring, with undo.
- One daily notification (19:00 by default) names the quota people not logged yet.

The value is the moment "I remember them and know what to say", not the bookkeeping. Every task should either lower the friction of logging or give a reason or a topic to talk about.

## 2. Decisions

### Made by the developer on 2026-11-03 — do not re-ask

| # | Decision |
|---|---|
| D1 | A new contact whose last talk is unknown is due at once: the ring is open («не помню = пора») |
| D2 | Contacts screen sections: «Сегодня» on top (the same people as Home's quota), then a neutral «Давно не общались», then «На связи» |
| D3 | The quota size is a setting from 1 to 3. 4 or 5 only after a warning: five good talks take about a whole day |
| D4 | The line «Остальные — завтра.» goes away |
| D5 | No publishing for now, no store. APKs are installed with adb |
| D6 | Statistics stays a tab |
| D7 | Documentation will move to Notion. This is a separate task and has not started; until then follow the doc rules of `CLAUDE.md` |
| D8 | «Дети» is not a requirement. It came from the 1.11 message «День рождения, дети, о чем поговорить — переделать», which was feedback on a v6 draft |
| D9 | A backup to Google Drive is needed now (BK1 + BK2) |
| D10 | addContact is reworked again: the developer dislikes v6. Mockup first |
| D11 | No calendar tab. The need behind it — see when I talk to whom, spread talks out or batch them — is covered by a quota forecast shown as a load strip in addContact (F1, F2) and by a per-weekday quota (F3) |
| D12 | The final `applicationId` is `keepthem.shredrik`. On 2026-11-03 no Google Play app used `keepthem.project`; the nickname makes the id unique for good |

### Defaults chosen by the reviewer

The developer may change these. If your task depends on one, name it in your plan.

| # | Default |
|---|---|
| DF1 | Batching works through a per-weekday quota (settings only, no migration), not by tying a contact to a weekday |
| DF2 | The forecast is shown only as a picture, never as text such as «в субботу». Voice rule 5 stays; the strip is a narrow exception recorded in an ADR |
| DF3 | The current install holds test data only, so `applicationId` changes now |
| DF4 | Import replaces all data after a confirmation. No merging |
| DF5 | Telegram / TDLib (phase 8) is out of the MVP: an ADR, and the dependency is removed |

### Kept on purpose — do not change

- Swipe navigation without a bottom bar (ADR-7/16).
- Dark theme only (ADR-13).
- The day quota is picked once and kept for the day (ADR-22/23).
- The voice rules in `docs/design/texts.md` §1.

## 3. Rules for every task

- **Process** (root `CLAUDE.md`):
  - work in a worktree on your own branch; never commit to `master`;
  - push only when the developer asks; the developer merges;
  - commit messages and messages to the developer are in Russian.
- **Build and tests:** `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest`. The developer checks each iteration by hand on a physical phone over adb.
- **Tests come first for domain, use case and ViewModel code.**
  - Tests mirror the packages under `app/src/test/java/com/example/keepthem/`.
  - Fakes live in `testutil/`: `FakeContactDao`, `DirectExecutorService`.
  - Follow the style of the existing tests, for example `DailyQuotaUseCaseTest` and `CreateContactUseCaseTest`.
- **Layers:** UI → ViewModel → use case → repository (`docs/ARCHITECTURE.md`).
  - New code never calls a use case from a fragment.
  - When you touch `TalkLogger`, `AddContactFragment` or `ThreeClosestSheet`, move their use case calls into a ViewModel.
- **One rule for "due".** After A1, every "should I talk to them" decision goes through the domain rule. The four status colours are only for drawing.
- **Big files:** `HomeFragment` (697 lines), `ContactDetailFragment` (753) and `StatusRingView` (767) are near the 800-line ceiling. Extract a part before adding to them.
- **UI:**
  - mockup first, approved by the developer, then code (an unagreed rework was rejected on 2026-10-30);
  - use the `/design-*` skills (`docs/DESIGN_SKILLS.md`);
  - give every visible UI change a row in `docs/design/ui-registry.md`.
- **Texts follow `docs/design/texts.md` §1:**
  - address the user as «ты»;
  - names stay in the nominative;
  - no gender for the user or the contact;
  - no temperature words;
  - no future and no predictions;
  - quiet when all is good;
  - no guilt;
  - errors say what to do;
  - no period at the end of a one-line text;
  - one word for one meaning (the dictionary in §1).

  Strings go into `strings.xml`, counts into `plurals`. Write new texts with `/design-copy`. Russian texts in this file are drafts.
- **Docs:**
  - after a code change, update the module card and the rows listed in `CLAUDE.md` under "Right after a code change";
  - shared docs (`DECISIONS`, `STATUS`, `MODULES`, `DATA_MODEL`, …) belong to the Librarian: put ADR drafts and doc changes into your report instead.
- **Secrets:** the keystore and its passwords are never in git.
- **Privacy:** notes and channel handles are private. No names on the lock screen; the existing public version of the notification stays.

## 4. Domain glossary (as of `ef913c9`)

- **Contact** has two fields that matter here:
  - `thresholdDays` — the rhythm, 1–365 (`<pkg>backend/contact/domain/ContactRules.java:9`);
  - `lastInteraction` — a cached timestamp of the last talk.
- **Status** (`Contact.java:61`):

  | Status | When |
  |---|---|
  | COLD | the limit is over |
  | HOT | the first third of the limit, 1–7 days (`ContactRules.java:18`) |
  | WARM | 40% or more of the limit is left |
  | CHILLY | less than 40% is left |

  Days are counted as `ms / DAY_MS`, not as calendar days.
- **Due** (`<pkg>usecase/home/DailyQuotaUseCase.java:112`): the limit is over, or it ends before the end of today.
- **Quota** (`DailyQuotaUseCase`):
  - up to `SIZE = 3` (line 28) due people;
  - picked once a day: the longest silence relative to the limit first, ties by name (lines 92–94);
  - kept for the day in SharedPreferences (`<pkg>backend/HomeQuotaPrefs.java`);
  - an empty pick is not kept.
- **Start mark:** an interaction with the comment `keepthem:start` (`Interaction.START_COMMENT`, `Interaction.isStart()`). It is written when a contact is created and is not a talk.
- **Logging a talk:**
  - `LogInteractionUseCase.execute` (line 60) always uses "now";
  - `InteractionDao.recordInteraction` (line 61) inserts the talk and raises `last_interaction`;
  - undo restores the previous value (lines 50–57).
- **Reminder:**
  - one daily one-time job at the reminder time (`ReminderScheduler.scheduleDaily`);
  - `CoolingCheckWorker` picks the quota itself (line 54);
  - `ReminderNotifier.notifyCooled` (line 44) posts one notification with names and no action buttons.

## 5. Iterations

Run them in this order. Size: S — up to a day, M — 2–4 days, L — a week or more.

| # | Iteration | Tasks | Done when | Size |
|---|---|---|---|---|
| 0 | Foundation | A0, I0.1–I0.4, BK1 | CI is green; the app installs under the new id; a backup comes back after a reinstall on the phone | S–M |
| 1 | One rule, honest start | A1, A2 | Home, Contacts «Сегодня», Statistics and the reminder name the same people; a new «не помню» contact is in the quota at once | M |
| 2 | Export and import | BK2 | A copy saved to Google Drive brings everything back on a clean install, reminders included | M |
| 3 | Quota to taste | A5, A4 | Quota 1–5 with a warning for 4–5; «ещё на одного» works; the notification follows the setting | S–M |
| 4 | Daily loop | A3, C1, C2 | A person can be skipped today; a talk can be logged as «вчера» or from the notification; the Home card shows what to talk about | M |
| 5 | Forecast and new addContact | F1, F2, F3 (if confirmed) | The sheet is approved and built; the load strip moves with the rhythm ruler | L |
| 6 | Before the beta | B4, B6, B7, leftovers of R1 | The scenario test is green; a talk can be logged with TalkBack; the developer has passed the checklist | M |
| — | Beta | 5–12 people for 2–3 weeks, APKs from the developer | — | — |

### After the beta (not in MVP v2)

- **C3 — birthday:**
  - DB v4 with `Migration3To4` and its test;
  - a morning notification;
  - the person goes first in that day's quota;
  - reading birthdays from the phone book probably needs `READ_CONTACTS` — check this.
- **C4** — a home-screen widget «Сегодня».
- **BK3** — automatic copy through the Drive API: scope `drive.appdata`, Google sign-in, an OAuth client bound to the signing key.
- A «Неделя» view in Contacts.
- Tying a contact to a weekday.
- A review of Statistics.
- A Telegram experiment through `NotificationListenerService`.

## 6. Task specs

### Iteration 0 — Foundation

**A0. Phone check of the current `master`.**
1. This needs adb, which STATUS says is not found. **Ask** the developer to install platform-tools and enable USB debugging.
2. Install the debug APK.
3. Run `/design-critique` and `/design-break` on Home, Contacts, addContact, the contact card, Settings and Statistics.
4. Check that the notification arrives at the reminder time.

Output: a list of findings in the phase file, no code. P0 findings feed the later iterations.

**I0.1. Final `applicationId`.**
- The id is `keepthem.shredrik` (D12).
- Change only `applicationId` in `app/build.gradle:10`.
- Keep the Java `namespace` and the packages `com.example.keepthem`: renaming them is a huge diff with no value.
- A new id is a new app on the phone; the old app keeps its data (DF3).

**I0.2. Own signing key.**
1. The developer creates a keystore outside the repo with `keytool -genkeypair …`.
2. The developer puts its path and passwords into `~/.gradle/gradle.properties`: `KEEPTHEM_STORE_FILE`, `KEEPTHEM_STORE_PASSWORD`, `KEEPTHEM_KEY_ALIAS`, `KEEPTHEM_KEY_PASSWORD`.
3. The agent adds `signingConfigs` that read these properties and uses them for both debug and release. When the properties are missing (CI), the build falls back to the default debug key.

Why: an APK update installs only over an app signed with the same key, and the default debug key dies with the PC. Whether a backup restore also needs the same key is not verified (BK1).

**I0.3. Remove TDLib and coroutines.**
- There are no TDLib or `kotlinx.coroutines` imports in `<pkg>` (checked).
- Remove `app/build.gradle:49` (TDLib) and `:63` (coroutines), and the coroutines entries in `gradle/libs.versions.toml` (lines 13, 33).
- Remove the jitpack repository in `settings.gradle:22` if no other `com.github.*` dependency needs it.
- Check `app/proguard-rules.pro` for TDLib keep rules.
- Draft the ADR "Telegram/TDLib out of MVP" (DF5) for the Librarian. The `:telegram` row in `MODULES.md` ("Planned modules") also goes to the Librarian.

**I0.4. CI.**
- `.github/workflows/android.yml`: runs on push and PR, Ubuntu, JDK 21 (Temurin), Gradle cache.
- It runs `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` and uploads the reports on failure.
- If lint fails on existing issues, add a baseline: `lint { baseline = file("lint-baseline.xml") }`.
- No signing secrets in CI. The developer pushes.

**BK1. Cloud backup on** — see section 7.

### Iteration 1 — One rule, honest start

**A1. One rule for "due".**
Modules: contact-domain, usecase, screen-main, screen-contacts, screens-stub (Statistics), reminders.

1. **Domain.** Move the logic of `DailyQuotaUseCase.isDue` (line 112) into `backend/contact/domain` (`ContactRules` or a small `DueRule` class), and make `DailyQuotaUseCase` use it. Delete `DailyQuotaUseCase.isOpen` (line 104): it has no callers.
2. **Contacts.**
   - `ContactsViewModel` gets today's quota from the `DailyQuotaUseCase` instance the ViewModel factory already holds (`<pkg>di/AppContainer.java:73`), plus the interactions.
   - `ContactSections` (line 31) builds three sections, and an empty section is hidden:
     - «Сегодня» — the quota ids, in quota order;
     - «Давно не общались» — due now but not in the quota;
     - «На связи» — everyone else.
   - Remove `ContactListItem.isWaiting` (`<pkg>frontend/activity_contacts/ContactListItem.java:112`).
3. **Statistics.** In `<pkg>frontend/activity_statistics/Statistics.java`, "time to talk" is CHILLY only (line 143) and `inTouch` is HOT + WARM (line 83). Make due contacts count as "time to talk" and the rest as "in touch". Adjust the labels with `/design-copy`.
4. **Home.** `HomeState` (lines 93, 115, 160) uses the domain rule.
5. **Reminders.** `CoolingDetector` already uses the quota. Check it, then rename it (for example `QuotaReminder`) together with its test and card.
6. **Other places.** Search for other uses of `ConnectionStatus.CHILLY` / `COLD` that decide something rather than draw it, and route them through the rule.

Tests:
- the domain rule at its boundaries: the limit ends at 23:59 today, at 00:00 tomorrow, is already over;
- `ContactSectionsTest`, `ContactsViewModelTest`, `StatisticsTest`;
- a consistency test: for one set of contacts, Home's quota, Contacts «Сегодня» and the reminder list hold the same ids.

Done when: on the phone, Home, Contacts «Сегодня», Statistics and the 19:00 notification name the same people.

**A2. Honest start.**
Modules: usecase, screen-main, screen-contacts, contact-detail, channel.

1. **Save.** In `<pkg>usecase/contact/CreateContactUseCase.java:139`, when `lastTalkAt == LAST_TALK_UNKNOWN`, save `lastInteraction = now − thresholdDays × DAY_MS`. The contact is then due at once and its ring is open. The start mark stays at `now`. A known last talk keeps today's behaviour.
2. **Display.** While a contact has no interaction except the start mark, show «Ещё не отмечали» (draft) instead of a day count. Find every place that renders the days since the last talk: the contact card, Contacts rows, the Home card. Statistics already skips start marks (`Statistics.java:166`).
3. **Order.** With equal rhythms, a contact added earlier already has the longer relative silence, so `pick` keeps the order of adding. No change needed.
4. **Phone number.** `<pkg>frontend/activity_main/ThreeClosestSheet.java:102` reads only the name. Read `Phone.NUMBER` the way `<pkg>frontend/activity_add_contact/AddContactFragment.java:311-323` does (mirror how that fragment launches its picker) and save it as the phone channel.
5. **Onboarding.** After «Трое главных», the three people form today's quota at once, so Home no longer says «Все на связи». Check that the onboarding texts (`today_start`, «Готово: начни с них») still fit.
6. **ADR draft:** "Unknown last talk = due at once". It reverses the choice made in the v6 handoff.

Tests:
- `CreateContactUseCaseTest`: unknown → due at once; known → unchanged;
- `CreateContactAtomicTest`;
- `ThreeClosestTest`.

Done when:
- three people added through «Трое главных» are today's quota at once;
- ten new contacts spread over several days according to the quota size.

### Iteration 2 — Export and import

**BK2** — see section 7.

### Iteration 3 — Quota to taste

**A5. Quota size from 1 to 5.**
Modules: screens-stub (`AppSettings`, Settings), usecase, screen-main, reminders.

1. **Setting.** `<pkg>backend/AppSettings.java` gets `getQuotaSize()` / `setQuotaSize(int)`: range 1–5, default 3, constants `QUOTA_MIN = 1`, `QUOTA_CALM_MAX = 3`, `QUOTA_MAX = 5`.
2. **One source for the size.** Replace `DailyQuotaUseCase.SIZE` (line 28) with a size argument. All callers must take the size from `AppSettings`, otherwise Home and the notification disagree again:
   - the factory (`AppContainer.java:73`);
   - `<pkg>reminders/CoolingCheckWorker.java:54`;
   - the static `pick` in `HomeState.java:115`.
3. **Mid-day change.**
   - If today's kept quota is shorter than the new size, top it up with the next due people that are not already in it and not skipped.
   - If the size goes down, today's list stays as it is; the new size applies from tomorrow.
4. **«Ещё на одного».**
   - When the quota is closed and others are still due (`HomeTexts.allGoodTitle`, line 54, already knows this), show the action «Есть время ещё на одного?» (draft).
   - It adds the next due person to today's quota, up to `QUOTA_MAX` for the day.
   - Remove «Остальные — завтра.» (`app/src/main/res/values/strings.xml:214`).
5. **Settings control.**
   - «Человек в день» (draft), from 1 to 5.
   - Choosing 4 or 5 opens a confirmation with a warning. Draft: «Пять разговоров — почти целый день», buttons «Оставить» and «Вернуть 3».
   - Mockup first; texts with `/design-copy`.
6. **Saved format.** `HomeQuotaPrefs` may need new keys (skipped ids, the extension for the day). It must still read the old saved value, which is a list of ids.

Tests, in `DailyQuotaUseCaseTest`:
- sizes 1, 3 and 5;
- top-up when the size goes up;
- nobody is removed when it goes down;
- extension up to 5;
- the worker and Home produce the same list from the same input.

**A4. Load line.**
- In contact-domain: `perDayLoad(contacts)` = Σ 1/`thresholdDays`, with unit tests.
- Settings shows under the quota control «С такими ритмами выходит около N разговоров в день» (draft, with plurals). Agree at the mockup whether it shows always or only when N is above the quota size.
- The Settings title «Лимит по умолчанию» stays: it is the developer's choice of 2026-10-31 (texts.md dictionary). Change it only if the developer approves «Новые контакты · Напомнить, если не общались».

### Iteration 4 — Daily loop

**A3. Skip today, log a past day.**
Modules: usecase, interaction, screen-main, contact-detail, reminders.

1. **Skip.**
   - `DailyQuotaUseCase.skipToday(UUID)` takes the person out of today's quota without a talk and without a replacement, so the day can still close.
   - The skip is kept with the day; the person can be picked again tomorrow.
   - UI: an item in the quota card menu («Не сегодня», draft) with undo in a Snackbar.
   - The reminder does not name skipped people.
2. **Past day.**
   - A `LogInteractionUseCase.execute` overload with `long at`, checking that `now − 365 days ≤ at ≤ now`.
   - `InteractionDao.recordInteraction` (line 61) raises `last_interaction`, and `raiseLastInteraction` (lines 30–34, `WHERE last_interaction < :timestamp`) already never lowers it. Keep it that way.
   - UI: «Мы пообщались» on the contact card offers «Сегодня / Вчера / Выбрать день» (date picker).
   - The Home button and the hold stay "now". Undo works the same way.

Tests:
- `LogInteractionUseCaseTest`: a time in range; a future time is rejected; a too old time is rejected; a past talk older than `lastInteraction` does not lower it;
- `DailyQuotaUseCaseTest`: skip.

**C1. Actions in the notification.**
Modules: reminders, channel, di.

1. `<pkg>reminders/ReminderNotifier.java:44` posts one child notification per quota person in a group, plus a summary. Keep the private lock-screen version.
2. Each child gets two actions:
   - «Поговорили» → `PendingIntent.getBroadcast` to a new `TalkActionReceiver` (in the manifest, `exported="false"`). It logs the talk through `LogInteractionUseCase` (channel null) off the main thread using `goAsync()`, cancels the child and updates the summary.
   - «Написать» → `PendingIntent.getActivity` straight to the favourite channel's intent (`ChannelLinks`, chosen as in `frontend/activity_main/FavouriteChannel`). Never start an activity from the receiver: Android 12+ blocks notification trampolines.

   All PendingIntents use `FLAG_IMMUTABLE` and a unique request code per contact.
3. Texts come from the notification templates in texts.md §3.3.

Tests: the pure parts (extras ↔ contact id, which actions a contact gets). The rest is checked by hand on the device.

**C2. What to talk about (the notes loop).**
Modules: notes, screen-main, contact-detail.

1. The Home quota card shows the contact's latest note in one line, even without a reminder. Today notes show only when they have a reminder.
2. After a talk is logged from Home or the card, an optional one-line prompt «Что запомнить к следующему разу?» (draft) saves a Note through `SaveNoteUseCase`. Skipping it costs one tap or nothing. Mockup first.
3. No migration: the notes table exists.

Tests: the latest note per contact (a device test in the style of `DaoV3Test`, or a repository fake); tests for `HomeState` / `MainViewModel`.

### Iteration 5 — Forecast and new addContact

**F1. `QuotaForecast`** — a pure class in usecase/home.

- **Input:** contacts, interactions, `now`, `ZoneId`, the number of days (28), and the size per day (`ToIntFunction<LocalDate>`).
- **Day 0** is today's kept quota (`quotaFor`), so the forecast matches Home.
- **Each later day:**
  1. Take local midnight from `java.time`, not by adding `DAY_MS` (DST).
  2. Run `DailyQuotaUseCase.pick` on the simulated contacts with that day's size.
  3. Record the picked ids and `overflow` = due count − picked.
  4. Assume every picked person is talked to at noon of that day: replace their `lastInteraction` in the simulated copy.
- **Output:** `List<DayPlan(LocalDate day, List<UUID> ids, int overflow)>`.
- **"What if" for addContact:** add the unsaved contact to the input.

Tests:
- three contacts with rhythm 7;
- overflow when the load is above the size;
- a new contact appears on the expected day;
- a DST change day.

**F2. New addContact sheet** (screen-add-contact).

Process: `/design-designer` → a v0 mockup in `docs/design/mockups/` → the developer approves → build → `/design-review-diff`. No code before the approval.

Requirements:
- **Name**, with import from the phone book (name and number).
- **Channels:** phone, Telegram and «Другое» by default; «ВКонтакте» is chosen inside «Другое» (developer, 1.11). Check what v6 already does.
- **«Когда общались»:** chips «Недавно / Месяц назад / Давно / Не помню» (draft). They map to `lastTalkAt` as follows; agree the exact mapping at the mockup.

  | Chip | `lastTalkAt` |
  |---|---|
  | Недавно | now − 3 days |
  | Месяц назад | now − 30 days |
  | Давно | due at once |
  | Не помню | due at once (D1) |
- **Rhythm:**
  - a ruler whose default is the default limit from Settings (developer, 1.11);
  - a wider range than 2–90 (`<pkg>frontend/activity_add_contact/ReminderTerm.java:11-12`); the domain allows 1–365.
- **Load strip:**
  - the next 4 weeks from F1, one column per day, height = people that day;
  - the new person is highlighted, days over the quota are marked;
  - it moves live with the ruler and the «Когда общались» chip;
  - no words about the future (DF2, ADR).
- **Notes** are optional.

Code: an `AddContactViewModel` holds the form state and calls `CreateContactUseCase`. Today the fragment calls it (`AddContactFragment.java:244`); the fragment should only render.

Tests: `AddContactViewModelTest` (validation, chip mapping, save), `ReminderTermTest`.

**F3. Per-weekday quota** — only if the developer confirms the need after using the app.
- `AppSettings` keeps a size per `DayOfWeek`, 0–5. 0 means no quota and no notification that day.
- Settings: a «Разные дни» toggle reveals the 7 values.
- `DailyQuotaUseCase`, `CoolingCheckWorker` and F1 take the size for the day.
- No migration.

### Iteration 6 — Before the beta

**B4. Scenario test and checklist.**
- A JUnit test with fakes walks the whole chain: create a contact with an unknown last talk → it is in today's quota → the reminder names it at the reminder time → log a talk → the day is closed → the reminder no longer names it.
- A manual checklist for the developer: install, add, quota, notification, log from the notification, undo, backup and restore, export and import.

**B6. Texts cleanup.**
- Apply the remaining tables of texts.md.
- Leave one «нет» button in «Поговорили?» (`app/src/main/res/layout/sheet_talked.xml`, lines 99 and 107). **Ask** which one stays.
- Delete the dead keys listed in texts.md (`default_welcome_message`, `welcome_waiting`, `days_in`, `contacts_filter_all`) after a grep confirms they are unused.
- Fix the old error text in `LogInteractionUseCase.java:37`.

**B7. Accessibility.**
- Add an `AccessibilityAction` «Отметить разговор» to `HoldTalkLayout` / `StatusRingView`, the way `DaysRulerView` does it.
- Add content descriptions to the rings («Аня · 12 дней без связи»).
- Check with TalkBack.

**R1. Refactors** — do them while touching the code, not as a separate task:
- `TalkLogger` → a ViewModel;
- `ReminderScheduler.rescheduleAll` (line 110): from a raw `Thread` to an executor;
- remove the legacy constructors of `CreateContactUseCase`;
- split the three big files listed in section 3.

## 7. Backup spec

### BK1. System backup to Google Drive (iteration 0)

**Facts** (checked on 2026-11-03 at developer.android.com/identity/data/autobackup):
- the copy is stored in a private folder of the user's Google Drive, up to 25 MB per app;
- it is end-to-end encrypted on Android 9+ when the phone has a screen lock; with `minSdk 31` that means always;
- it runs at most once in 24 hours, when the phone is idle and on Wi-Fi, and only if the user turned backup on;
- it is restored when the app is installed: from a store, while setting up a new phone, or with `adb install`;
- during a backup Android starts the base `Application`, not `KEEP_THEM_APP`.

**Not verified:** whether restore needs the same signing key. Test it (I0.2).

**Do:**
1. In `app/src/main/res/xml/data_extraction_rules.xml`, include `database` and `sharedpref` in `<cloud-backup>`. Keep `<device-transfer>` as it is.
2. `backup_rules.xml` (`fullBackupContent`) only applies to Android 11 and lower, so with `minSdk 31` it is unused. Align it or remove the attribute.
3. **Reminders after restore.** WorkManager jobs are not part of the copy. On app start, if a marker file in `Context.getNoBackupFilesDir()` is missing, call `ReminderScheduler.rescheduleAll` and create the marker. No-backup files are never copied, so a restored install has no marker.
4. **Settings:** one quiet line about the copy (draft: «Копия — в резервной копии Google этого телефона»), with `/design-copy`.
5. **ADR draft "Cloud backup on".** It reverses the comment in `data_extraction_rules.xml` that the data never goes to the cloud backup. Reason: the copy is encrypted and lives in the user's own account, and losing the phone loses everything.

**Check on the phone:**
1. Google backup is on in the system settings.
2. `adb shell bmgr backupnow <applicationId>`.
3. `adb uninstall <applicationId>`, then `adb install app-debug.apk`.
4. Contacts, history and notes are back, and reminders fire.

### BK2. Export and import a file (iteration 2)

**New module `backup`:**
- `backend/backup`: format DTOs, reader and writer with Gson (already a dependency, `app/build.gradle:54`);
- `usecase/backup`: `ExportDataUseCase`, `ImportDataUseCase`;
- a new card `docs/modules/backup.md` from `docs/templates/module.md`; the `MODULES.md` row goes through the Librarian.

**Format** (JSON, UTF-8):

```json
{
  "format": "keepthem-backup",
  "version": 1,
  "exportedAt": 1762156800000,
  "settings": { "defaultThresholdDays": 14, "reminderEnabled": true, "reminderMinutes": 1140 },
  "contacts": [],
  "interactions": [],
  "notes": [],
  "channels": []
}
```

- Rows mirror the Room entities field by field: `ContactEntity`, `InteractionEntity`, `NoteEntity`, `ContactChannelEntity`. UUIDs are strings, times are epoch ms, enums are stored by name.
- DTOs are records; never serialise entities directly.
- New settings join `settings` when they appear (`quotaSize` after A5). A missing setting keeps its default.

**Export:**
- Settings → «Сохранить копию» → `ACTION_CREATE_DOCUMENT` (`application/json`, name `keepthem-YYYY-MM-DD.json`). The system picker lets the user choose Google Drive.
- Read all tables in one read transaction, off the main thread.

**Import:** Settings → «Восстановить из копии» → `ACTION_OPEN_DOCUMENT`, then:
1. Parse and validate everything first: the format, version ≤ 1, unique ids, every reference points to a contact in the file, ranges (`thresholdDays` 1–365).
2. Confirm. Draft: «Заменить все данные копией от 3 ноября?»
3. One Room transaction: delete all, insert all.
4. Clear `HomeQuotaPrefs`.
5. Cancel and reschedule the reminders.

On any error nothing changes, and the message says what to do (texts.md rule 9).

**Privacy:** the file is not encrypted and contains notes. Say so plainly next to the button (draft, `/design-copy`).

**Tests:**
- a JUnit round trip: entities → JSON → equal entities;
- validation failures: a bad version, a broken reference, a duplicate id;
- import into a fake store is all or nothing;
- a device test for the replace-all transaction, like `DaoV3Test`.

## 8. Module index

| Module card (`docs/modules/`) | Tasks |
|---|---|
| contact-domain | A1 (rule), A4 (load) |
| contact-data, repository | BK2 (read all); C3 later |
| database | BK2 (replace all); C3 later (v4) |
| interaction | A3 (past day) |
| notes | C2 |
| channel | A2 (number), C1 («Написать») |
| usecase | A1, A2, A3, A5, F1, F3, BK2 |
| backup (new) | BK2 |
| reminders | A1, A3 (skipped people not named), A5, BK1 (reschedule), C1, F3 |
| screen-main | A1, A2, A3, A5, C2 |
| screen-contacts | A1, A2 (display) |
| screen-add-contact | F2 |
| contact-detail | A2 (display), A3 (past-day UI), C2, B6 |
| screens-stub (Settings, Statistics, `AppSettings`) | A1, A4, A5, F3, BK1, BK2 |
| helpers | B7, R1 |
| di, app | wiring; the BK1 marker check on start |
| build and infra (not a module) | I0.1–I0.4 |

## 9. Do not do in MVP v2

- A calendar tab or a month view (D11).
- TDLib, or logging in to the user's Telegram account.
- New animations or glow polish before the beta.
- Streaks, points, or «ты пропустил N дней».
- Sync, accounts, a light theme.
- Channel statistics, until talks record their channel.
- A «Дети» field (D8).
- Renaming Java packages along with the `applicationId`.
- Fragments calling use cases in new code.
- Rewording texts outside your task.

## 10. Open questions for the developer

Ask each one before the task that needs it.

| # | Question | Blocks |
|---|---|---|
| Q1 | The final `applicationId` — answered: `keepthem.shredrik` (D12) | — |
| Q2 | adb and a phone with USB debugging | A0, and the check of every iteration |
| Q3 | Which «нет» button stays in «Поговорили?» | B6 |
| Q4 | When the docs move to Notion (D7). If soon, do not update module cards that will be dropped | every iteration |
