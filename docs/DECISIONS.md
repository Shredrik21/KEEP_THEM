# Decision log (ADR)

> Answers "why this way". Decisions are never deleted: if we change our mind, add a new one with status "replaces ADR-N" and mark the old one "replaced by ADR-M". Template: [templates/adr.md](templates/adr.md).

| ADR | Decision | Status | Date |
|---|---|---|---|
| [ADR-0](#adr-0) | Claude never commits | accepted | 2026-10-23 |
| [ADR-1](#adr-1) | MVVM: ViewModel + LiveData | accepted | 2026-10-23 |
| [ADR-2](#adr-2) | Manual DI (AppContainer), no Hilt | accepted | 2026-10-23 |
| [ADR-3](#adr-3) | Telegram via TDLib, separate module `:telegram` | accepted | 2026-10-23 |
| [ADR-4](#adr-4) | Channels: CALL, TELEGRAM, VK, MEET | accepted | 2026-10-23 |
| [ADR-5](#adr-5) | Notes are always tied to a contact | accepted | 2026-10-23 |
| [ADR-6](#adr-6) | Context: nested CLAUDE.md + docs/, no vector DB | replaced by ADR-8 | 2026-10-23 |
| [ADR-7](#adr-7) | Single `MainActivity`, swipe navigation between screens, no bottom navigation | accepted (changed) | 2026-10-23 |
| [ADR-8](#adr-8) | Module cards in docs/modules/ instead of nested CLAUDE.md | accepted | 2026-10-23 |
| [ADR-9](#adr-9) | Input validator in `actions`, repository main thread as an `Executor` | partly replaced by ADR-10 | 2026-10-23 |
| [ADR-10](#adr-10) | Contact creation is a use case in package `usecase`; `actions` stays for navigation only | accepted | 2026-10-23 |
| [ADR-11](#adr-11) | ViewModel gets `LiveData` and `LongSupplier` via constructor; repository main executor from `AppContainer` | accepted | 2026-10-23 |
| [ADR-12](#adr-12) | Agent-facing docs in English, developer-facing docs in Russian | accepted | 2026-10-23 |
| [ADR-13](#adr-13) | MVP ships with the dark theme only | accepted | 2026-10-23 |
| [ADR-14](#adr-14) | Interaction history in its own table; `last_interaction` is a cache updated in the same transaction | accepted | 2026-10-24 |
| [ADR-15](#adr-15) | Instrumented tests via `adb shell am instrument`, not `connectedAndroidTest` | accepted | 2026-10-24 |
| [ADR-16](#adr-16) | Hybrid navigation: Navigation component + `ViewPager2` pages (refines ADR-7) | accepted | 2026-10-24 |
| [ADR-22](#adr-22) | Home day quota of at most 3 people, kept for the day in SharedPreferences | accepted | 2026-10-29 |

---

### ADR-0
**Decision:** only the developer commits. **Why:** the developer controls the history. **Consequence:** rule in the root `CLAUDE.md`; a phase DoD ends with "changes wait for commit".

### ADR-1
**Decision:** ViewModel + `LiveData<UiState>`. **Why:** removes the IO-thread bug, survives rotation, dependencies are already in place. **Cost:** boilerplate in Java.

### ADR-2
**Decision:** manual `AppContainer` in Application. **Why:** ~30 classes, AGP 9 without Kotlin — Hilt is a tooling risk here. **Revisit:** when there are more than 15 dependencies.

### ADR-3
**Decision:** TDLib in Gradle module `:telegram` behind the `MessengerActivitySource` interface; `api_id`/`api_hash` in `local.properties`, not in git. **Why:** automatic Telegram tracking is a key goal; the app must build and run without the module, intents remain the fallback.

### ADR-4
**Decision:** channels CALL, TELEGRAM, VK, MEET; the user links a contact to accounts by hand. **Consequence:** a new channel = enum migration.

### ADR-5
**Decision:** `notes.contact_id NOT NULL`. **Revisit:** if shared notes are needed.

### ADR-6
**Status:** replaced by ADR-8. **Decision:** root `CLAUDE.md` (manifest, imports `@docs/STATUS.md`) + `CLAUDE.md` in each module + `docs/`. No vector DB needed (all code ≈ 35k tokens). **Revisit:** at > 50k lines of code.

### ADR-7
**Status:** accepted 2026-10-23 in a changed form (developer, via the Designer). **Was proposed:** one `MainActivity` + Navigation component. **Decision:** `MainActivity` stays the only Activity; screens become fragments; the user moves between main screens by swiping; no BottomNavigation. **Open (closed by ADR-16):** Navigation component is used for non-swipe destinations. **Why:** developer's choice of interaction; one Activity keeps back stack and state simple.

### ADR-8
**Status:** accepted · **Date:** 2026-10-23 · **Phase:** 0a

**Context:** nested `CLAUDE.md` files lie deep in `app/src/main/java/...`; the PC folder-access tools do not read them; modules were described in two schemes at once.
**Decision:** one card per module in `docs/modules/<module>.md` from `templates/module.md`; module status lives only in `MODULES.md`. Root `CLAUDE.md` and `docs/` stay, no vector DB (as in ADR-6).
**Alternatives:** nested `CLAUDE.md` (ADR-6) — unreachable for agents on the PC and loaded only when package files are read.
**Consequences:** cards are updated right after code changes (rule in the root `CLAUDE.md`); phase DoD checks cards against code. Revisit at > 50k lines of code.

### ADR-9
**Status:** accepted · **Date:** 2026-10-23 · **Phase:** 1

**Context:** form input validation and repository threading must be covered by JUnit tests without Robolectric and Mockito (new libraries are out of phase 1 scope).
**Decision:** (1) `ContactInputValidator` lives in `actions/contact` next to `CreateContactAction` and calls no Android API (logging is done by the action). (2) `ContactRepository` delivers callbacks through `Executor main`; the public constructor passes `Handler(mainLooper)::post`, a package-private constructor accepts any `Executor` for tests.
**Alternatives:** validator in `contact/domain` (would mix form-string parsing with the model); Robolectric for `Handler` (new dependency, slow tests).
**Consequences:** in phase 2 the validator moves to the form ViewModel or a use case; `Executor main` stays the test seam. **Update (phase 2, ADR-10/11):** the validator moved to `usecase/contact`; the `Handler` constructor was removed, the only `ContactRepository` constructor is public and takes `Executor main`.

### ADR-10
**Status:** accepted · **Date:** 2026-10-23 · **Phase:** 2

**Context:** `CreateContactAction` mixed the "click action" role with a business operation, took the repository from static `KEEP_THEM_APP` and was untested; the target architecture has a use case layer.
**Decision:** contact creation is `usecase/contact/CreateContactUseCase` (repository and clock via constructor, provided by `AppContainer.createContactUseCase()`); `ContactInputValidator` moves there too. `actions` keeps only `Action`, `ActionBinder` and navigation actions until phase 4.
**Alternatives:** keep `CreateContactAction` with an injected repository (keeps the role confusion); an add-form ViewModel now (out of scope — the screen is reworked in phase 4).
**Consequences:** `AddContactFragment` calls the use case directly for now; new scenarios (`LogInteractionUseCase`, phase 5) go to `usecase`; `actions` is removed in phase 4.

### ADR-11
**Status:** accepted · **Date:** 2026-10-23 · **Phase:** 2

**Context:** ViewModels must be tested on the JVM without Robolectric and Mockito with a fixed `now`; `ContactRepository` created `Handler(mainLooper)` itself.
**Decision:** a ViewModel takes `LiveData<List<Contact>>` and `LongSupplier clock`; `ViewModelFactory` (package `di`) passes `repository.observeAll()` and `System::currentTimeMillis`. `AppContainer` passes `Context.getMainExecutor()` to `ContactRepository`. Tests use `InstantTaskExecutorRule` (`arch.core:core-testing`) and `unitTests.returnDefaultValues` for `android.util.Log`.
**Alternatives:** ViewModel takes `ContactRepository` (the test would have to build a repository with a fake DAO); `AndroidViewModel` with `Application` (pulls Android into the test).
**Consequences:** status is recomputed on every data change, not on a timer: a screen left open does not recompute statuses by itself (return to this in phase 6 or 9).

### ADR-12
**Status:** accepted · **Date:** 2026-10-23 · **Phase:** between 2 and 3

**Context:** the spec was all in Russian. Agents read most of it; English text takes 2–3× fewer tokens and agents read it a little more precisely. The developer reads the progress and product documents.
**Decision:** agent-facing docs in English: `CLAUDE.md`, `MODULES.md`, `modules/`, `ARCHITECTURE.md`, `DATA_MODEL.md`, `LIBRARIES.md`, `DECISIONS.md`, `phases/phase-N.md`, `templates/` (except `status-entry.md`). Developer-facing docs stay in Russian: `STATUS.md`, `CHANGELOG.md`, `VISION.md`, `docs/README.md`, `docs/design/`. Talk to the developer and commit messages — Russian.
**Alternatives:** everything in Russian (more tokens); everything in English (the developer reads progress and design in Russian).
**Consequences:** rule in the root `CLAUDE.md`; `/sync-docs` uses the English card labels ("Verified against code", "Depends on"). Old phase briefs `phase-N-brief.md` were not translated (no longer part of the spec).

### ADR-13
**Status:** accepted · **Date:** 2026-10-23 · **Phase:** 10 (affects all UI phases)

**Context:** the current theme is a dark "neon night"; supporting a light theme doubles colour tokens and UI checks.
**Decision:** the MVP has the dark theme only. Status scale and palette: `docs/design/tokens.md`.
**Alternatives:** light + dark following the system (more work, not needed for the MVP).
**Consequences:** no `values-night` split and no light palette in the MVP; revisit after release.

### ADR-14
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 3

**Context:** v2 kept history as a JSON list in `contacts.interaction_checker`; it could not be queried, joined or tested, and the status needs the latest interaction for every contact on every list update.
**Decision:** history lives in table `interactions` (FK CASCADE, index `(contact_id, timestamp)`). `contacts.last_interaction` stays as a cache; `InteractionDao.recordInteraction` inserts the row and raises the cache in one `@Transaction`; a new contact is created with its first interaction in one `@Transaction`.
**Alternatives:** compute status with `MAX(timestamp)` JOIN on every read (slower list, more complex DAO); keep JSON (no queries, no FK).
**Consequences:** every write of an interaction must go through `recordInteraction`, otherwise the cache drifts; the cache only goes up (deleting an interaction does not lower it — revisit in phase 5 if deletion is added).

### ADR-15
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 3

**Context:** `connectedAndroidTest` uninstalls the app after the run and wipes its data; the developer tests on a personal phone with real contacts.
**Decision:** run instrumented tests with `adb shell am instrument -w -e package <package> com.example.keepthem.test/androidx.test.runner.AndroidJUnitRunner` after installing the app and test APKs.
**Alternatives:** `connectedAndroidTest` (loses data); emulator only (does not check the real upgrade).
**Consequences:** phase cards and the executor use `am instrument`; before an upgrade that changes the schema, back up the DB if the data matters.

### ADR-16
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 4 · refines ADR-7

**Context:** ADR-7 fixed one `MainActivity` and swipe navigation without bottom navigation, but left open how screens opened on top of the pages (AddContact now; contact screen, notes, history in phase 5; deep links in phase 6) are navigated.
**Decision:** `MainActivity` hosts a `NavHostFragment`. The start destination of `nav_graph.xml` is `PagerFragment` with `ViewPager2` (Home → Contacts → Statistics → Settings, swipes; menu buttons call `setCurrentItem`). Everything opened on top of the pages is its own destination in `nav_graph.xml` (AddContact now). Back: Navigation pops overlays; on a non-Home page → Home (`OnBackPressedCallback` in `PagerFragment`); on Home → exit.
**Alternatives:** `ViewPager2` only with manual fragment transactions for overlays (own back stack and argument passing); Navigation only with swipe gestures emulated (no real paging).
**Consequences:** dependencies `navigation-fragment`, `navigation-ui` 2.9.0, `viewpager2` 1.1.0; Safe Args is not added yet (no destination takes arguments; add it with the contact screen in phase 5); deep links (phase 6) are declared in the graph; a BottomSheet AddContact (backlog) becomes a `<dialog>` destination without rewriting; `actions` package is deleted.

### ADR-17
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 5

**Context:** phase 5 needs the contact screen, "I contacted them" and notes CRUD. The old `AddNoteFragment`/`EditNoteFragment` were fully commented out against the deleted v2 schema; Safe Args was postponed in ADR-16.
**Decision:** one contact screen (`contactDetail` destination) holds status, "I contacted them", channels, notes, history and edit/delete; notes are edited inline (tap fills the field, long tap deletes) instead of separate note screens. The contact id is passed as a `Bundle` string (`ContactDetailFragment.args`), without Safe Args. Use cases write through small interfaces (`Recorder`, `Store`, `ExtrasWriter`) bound in `AppContainer`.
**Alternatives:** revive the two note fragments as graph destinations (more screens, more navigation for a one-line note); Safe Args plugin (one string argument does not justify a Gradle plugin on AGP 9).
**Consequences:** `frontend/notes` deleted; contact and its form extras are saved in two transactions; adding Safe Args later is a local change.

### ADR-18
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 6

**Context:** the phase card left the reminder rule open (CHILLY, COLD or a digest); the developer cancelled manual decisions for this run.
**Decision:** every 12 hours (`PeriodicWork`, configurable later) one grouped notification lists contacts whose status crossed into CHILLY or COLD since the previous check; each contact is reported once per step. A note with a date gets a `OneTimeWork` at that date, 10:00 of the chosen day. A tap opens the contact screen (deep link via `NavDeepLinkBuilder`; for several contacts — the pager). `POST_NOTIFICATIONS` is asked once at start on API 33+. Reminders can be switched off in `ReminderSettings`.
**Alternatives:** a daily digest of all CHILLY/COLD contacts (repeats the same names every day); exact alarms (`SCHEDULE_EXACT_ALARM`, extra permission, battery cost).
**Consequences:** dependency `work-runtime` 2.10.0; timing is inexact under Doze; the developer can change the rule in phase 9 settings.

### ADR-19
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 7

**Context:** channel buttons must open the right app and the visit must end up in history.
**Decision:** URIs are built in plain Java (`ChannelLinks`): CALL → `ACTION_DIAL tel:` (no `CALL_PHONE` permission), TELEGRAM → `tg://resolve?domain=` and `https://t.me/` if no app, VK → `https://vk.com/`, MEET has no app and is logged by hand. Launch goes through `startActivity` with `ActivityNotFoundException` fallback instead of `resolveActivity` (no `<queries>` in the manifest). When the user returns (`onResume`), a dialog asks "Получилось поговорить?"; "Да" writes the interaction with that channel.
**Alternatives:** log the interaction automatically on launch (logs calls that did not happen); `<queries>` + `resolveActivity` (manifest entries per app).
**Consequences:** history gets the real channel; the question also appears if the user returns without talking.

### ADR-20
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 9 (and 8)

**Context:** statistics and settings had to be filled without the developer; phase 8 needs Telegram `api_id`/`api_hash` and an answer about TDLib functions.
**Decision:** statistics are text rows computed in plain Java (`Statistics.of`), no chart library; settings live in two SharedPreferences files (`app` for the default limit, `reminders` for reminders) instead of DataStore or a Room table; greetings are chosen by `WelcomeMessages.pick` from status counters and hour. Phase 8 is postponed (⏸ in STATUS) until the developer provides keys and answers.
**Alternatives:** MPAndroidChart for charts (new dependency, design work); DataStore (Kotlin-first API, coroutines).
**Consequences:** no new dependencies; charts and Telegram are after-MVP items.

### ADR-21
**Status:** accepted · **Date:** 2026-10-24 · **Phase:** 10

**Context:** release prep without the developer: publishing target, languages, `applicationId`, icon and signing need their decision or their keys.
**Decision:** done now — R8 for release with explicit keep rules, `versionName` `1.0-mvp`, all user-visible text in Russian (validator messages translated; use-case messages stay Java constants because use cases have no `Context`), monochrome notification icon. Postponed to "Отложено": `applicationId` (changing it makes a new app on the phone without the current data), signing config, app icon, publishing and languages.
**Alternatives:** move use-case errors to `strings.xml` through error codes (more code for one language); change `applicationId` now (the developer's installed data would stay in the old app).
**Consequences:** `assembleRelease` builds an unsigned, shrunk APK; publishing needs the postponed items.

### ADR-22
**Status:** accepted · **Date:** 2026-10-29 · **Phase:** after MVP (Home day quota)

**Context:** Home listed every contact that is not in touch (CHILLY/COLD), so with many cold contacts the day goal was too big and grew during the day. The developer asked for a fixed day quota of at most three people.
**Decision:** `usecase/home/DailyQuotaUseCase` picks min(3, not in touch) once a day — not in touch this morning (by the last talk before local midnight) or now, longest silence relative to the limit first, ties by name — and keeps it in SharedPreferences `home_quota` (`day` = local midnight in ms, `ids` = UUIDs joined by commas) through `backend/HomeQuotaPrefs`. The same day reuses the kept ids: a talk does not bring in a new person, a deleted contact drops out without replacement; a new midnight picks again. An empty pick is not kept, so someone who cools down later the same day still gets a quota. Until interactions are loaded the pick is shown but not kept.
**Alternatives:** a Room table `daily_quota` (migration v3→v4 for two values that only matter today); recompute the quota on every change without keeping it (a talk would pull in the next cold contact, the goal never closes).
**Consequences:** no DB migration; the quota is lost if app data is cleared (a new pick that day); a time-zone change moves midnight and picks again.
