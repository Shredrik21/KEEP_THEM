# Plan: KEEP THEM! — finish the app (draft)

**Status**: DRAFT — awaiting user confirmation, no code changed
**Date**: 2026-10-23
**Complexity**: Large (split into phases, one orchestrator run per phase)
**Inputs**: inline survey + ecc:architect review (session 2026-10-23)

## Summary
Personal relationship keeper: contacts with a "threshold days" limit, status
HOT/WARM/CHILLY/COLD from `lastInteraction`. Domain/data layers for contacts are
clean; UI is mostly shells, notes are disconnected, build is broken (1 error),
no tests, destructive DB migration.

## Current state (facts)
| Area | State |
|---|---|
| Build | FAILS: `ContactsActivity.java:25` uses `R.id.recycler_view_contacts`, layout id is `contacts_recycler_view` |
| Contacts domain/data | `Contact` (immutable, status calc), `ContactEntity`/`Dao`/`Mapper`, `ContactRepository` (callbacks + single-thread executor) |
| Repository bugs | read callbacks run on IO thread (`getAllContacts`, `getContactById`); `deleteContact` nests `io.execute`; `mapAll` null check after allocation |
| Add contact | works (validation in `CreateContactAction`, saves to Room); `thresholdDays` not null-checked |
| Contacts screen | no adapter/data wiring |
| Main screen | status counts hardcoded 15/16/13/1; greeting static |
| Notes | `Note`/`NoteDao` not in `@Database`, no `contactId`; `AddNoteFragment`/`EditNoteFragment` fully commented out |
| Interactions | `List<String>` JSON column, no "I contacted them" flow; `lastInteraction` set only on create |
| Statistics / Settings | empty activities |
| Connect with VK/Telegram/Calls | buttons only; TDLib dependency declared but unused |
| DB | version 2, `fallbackToDestructiveMigration`, no exported schema |
| Tests | only `ExampleUnitTest` |
| Gradle | material declared twice (1.14.0 + 1.9.0); cardview used but not declared; wrapper `distributionUrl` = local `file:///`; R8 off |

## Patterns to mirror
| Category | Source | Pattern |
|---|---|---|
| Module layout | `backend/contact/{data,domain}` | feature package with `data` (Entity/Dao/Mapper) and `domain` (immutable model + Rules) |
| Validation / errors | `actions/contact/CreateContactAction.java` | validate → `Listener.onFailed(String)`; `Log.w/e` with class TAG |
| Domain model | `backend/contact/domain/Contact.java` | final fields, ctor validation, static `create(...)`, unmodifiable lists |
| Data access | `backend/repository/ContactRepository.java` | executor + main Handler (to be replaced with LiveData reads) |
| Tests | none | JUnit4 under `app/src/test/java/com/example/keepthem/` |

## Target architecture (from ecc:architect)
- MVVM: `ViewModel` + `LiveData<UiState>`; actions become use cases with constructor-injected repositories.
- DAOs return `LiveData` for reads; writes on executor.
- Manual DI `AppContainer` in Application + `ViewModelProvider.Factory` (no Hilt for now).
- New `interactions` table (FK contacts, CASCADE, index `(contact_id, timestamp)`); `lastInteraction` kept as cache updated in `@Transaction`.
- `notes` gets `contact_id` FK; Note becomes immutable domain + entity + mapper.
- Room migration v2→v3 hand-written, `exportSchema = true`, `MigrationTestHelper` test; drop destructive fallback.
- Single Activity + Navigation component (Main / Contacts / AddContact / ContactDetail / Statistics / Settings).
- WorkManager periodic check → notification when a contact goes COLD; `POST_NOTIFICATIONS` on API 33+.
- Channels via intents (`tel:`, `tg://resolve`, `https://vk.com/...`); TDLib postponed.

## Phases
Each phase = one orchestrator run (suggested command in brackets).

### Phase 0 — Green build & hygiene [/orch-fix-defect]
- Fix `R.id.recycler_view_contacts` → `contacts_recycler_view`.
- Gradle: remove duplicate material 1.9.0, add `androidx.cardview` to `libs.versions.toml`, restore https `distributionUrl`.
- Commit the pending refactor (renames/moves in working tree) first as its own commit.
- Validate: `./gradlew :app:assembleDebug`

### Phase 1 — Data layer correctness + first tests [/orch-fix-defect, /orch-refine-code]
- `ContactRepository`: post read results to main; fix `deleteContact`; fix `mapAll`.
- Null-check in `CreateContactAction.validate`.
- JUnit tests: `Contact.getConnectionStatus(now)` boundaries (80/40/0%), ctor validation, `CreateContactAction` validation (extract validator to pure class).
- Validate: `./gradlew :app:testDebugUnitTest`

### Phase 2 — MVVM + DI foundation [/orch-refine-code]
- `AppContainer` (db, executor, repos, use cases) replacing static `KEEP_THEM_APP` getters.
- `ContactDao.observeAll(): LiveData<List<ContactEntity>>`; repository `observeAll()`.
- `MainViewModel`: status counts grouped by `ConnectionStatus` → replace hardcoded circles.
- `ContactsViewModel` + `ContactAdapter` (ListAdapter/DiffUtil) → real contacts list.

### Phase 3 — Schema v3: Interactions + Notes [/orch-add-feature]
- Entities `InteractionEntity`, `NoteEntity(contactId)`; domain `Interaction`, `Note`; DAOs/mappers/repos.
- `Migration(2,3)` (+ migrate JSON history if parseable), `exportSchema`, `room.schemaLocation`, migration test (androidTest).
- Remove `fallbackToDestructiveMigration`.

### Phase 4 — Navigation component [/orch-refine-code]
- Single `MainActivity` + `nav_graph.xml`; convert Contacts/Statistics/Settings to Fragments; AddContact as destination.
- Remove `ActionBinder`, `OpenActivityAction`, `OpenFragmentAction`, `FragmentBackAction` after migration.
- Back press / Up handled by NavController (closes TODO in `MainActivity`).

### Phase 5 — Core features [/orch-add-feature, one run per feature]
1. Contact detail screen: status, history, notes, edit/delete contact.
2. "I contacted them" → `LogInteractionUseCase` (channel + comment), updates `lastInteraction`.
3. Notes CRUD (revive `AddNoteFragment`/`EditNoteFragment` on new repo, bound to contact).
4. Add-contact form: notes list + channel handles (`ContactChannel(contact_id, type, handle)`).

### Phase 6 — Reminders [/orch-add-feature]
- WorkManager periodic worker (12–24h): contacts becoming COLD/CHILLY → grouped notification; note `notification_date` → OneTimeWork.
- Notification channel, `POST_NOTIFICATIONS` runtime request, tap → contact detail deep link.

### Phase 7 — Channels [/orch-add-feature]
- Calls `ACTION_DIAL`, Telegram `tg://resolve?domain=` / `https://t.me/`, VK `https://vk.com/`.
- After return → prompt "did you talk?" → log interaction.
- Decide on TDLib: remove dependency for now (recommended) or isolate in separate module later.

### Phase 8 — Statistics & Settings [/orch-add-feature]
- Statistics: distribution by status, interactions per period, "most neglected" contacts.
- Settings: default threshold days, reminder frequency/time, notifications on/off (SharedPreferences/DataStore).
- Dynamic greetings (HightLights.txt item 3) via `WelcomeMessageHelper`.

### Phase 9 — Release prep [/orch-refine-code]
- Enable R8 + keep rules (Room, Gson), strings to resources (mixed EN/RU toasts), app id not `com.example.*`, icons, versioning.

## Validation
```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest   # migration test, needs emulator
./gradlew :app:lintDebug
```

## Risks
| Risk | Likelihood | Mitigation |
|---|---|---|
| Data loss via destructive migration | High once users exist | Phase 3 before any real install |
| IO-thread callbacks crash UI | High | Phase 1 |
| TDLib scope creep (auth, privacy, APK size, wrapper maintenance) | High if started early | intents first, TDLib last/optional |
| Navigation rewrite breaks existing UI | Medium | do after MVVM, screens are small |
| Hilt/AGP 9 tooling issues | Medium | manual DI |
| Notification permission / Doze | Low-medium | WorkManager, runtime permission UX |
| Local-only wrapper URL blocks other machines/CI | Medium | Phase 0 |

## Decisions (user, 2026-10-23) — override anything above
- **NO COMMITS by Claude, ever.** User commits manually. Put this rule in the root CLAUDE.md.
- **Phase 0 change:** user cleans up the uncommitted refactor (some files to rewrite/delete) before 0b.
  0a = create context system (root + module CLAUDE.md, docs/), can start now. 0b = build/Gradle fixes after cleanup.
- **TDLib is a core goal** (auto-detect Telegram activity). New phase between intents and statistics:
  Phase 7 = intents (CALL / TELEGRAM / VK / MEET), Phase 8 = Telegram via TDLib (separate `:telegram`
  Gradle module behind `MessengerActivitySource`; 8a module + wrapper build, 8b login flow phone→code→2FA,
  8c last-message dates → `LogInteractionUseCase`; `api_id`/`api_hash` in local.properties, never in git).
  Old phases 8 → 9 (Statistics & Settings), 9 → 10 (Release).
- **Channels:** CALL, TELEGRAM, VK, MEET. User links a contact to external accounts manually (phone, @tg, vk id).
- **Notes:** always tied to a contact (`contact_id NOT NULL`); global notes later if needed.
- **Context system:** nested module CLAUDE.md (auto-loaded) + docs/STATUS.md (imported via @) +
  docs/phases/phase-N.md + docs/ARCHITECTURE.md, DATA_MODEL.md, DECISIONS.md. Docs update is part of DoD.
- **Vector DB:** no (whole codebase ≈ 35k tokens).
- **Device tests:** physical phone via USB/adb (no emulator).
- **Deferred:** reminder rules (decide at phase 6), publishing/language (decide at release phase).

## Open questions for user
1. Navigation: single Activity + Navigation component (recommended; explained in chat 2026-10-23) — awaiting confirmation.
2. TDLib: which concrete features (last-message date, auto-log, Telegram calls, unread…)?
   Wrapper readiness: does `tdlib-jna-android:1.2.0` work on Android now (HightLights.txt item 2)?

## Acceptance
- [ ] Build green, unit tests green, migration test green
- [ ] Main counts / contacts list from DB
- [ ] Log interaction, notes, reminders working
- [ ] No destructive migration in release
