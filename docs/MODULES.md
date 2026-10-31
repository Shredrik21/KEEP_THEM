# Module registry

> Summary: what a module does, what it depends on, how ready it is. **Module status is stored only here**; cards do not repeat it. Details are in `modules/<module>.md`.
> Package root: `app/src/main/java/com/example/keepthem/`. Verified against code 2026-10-24, phase 10 (JVM: 88 tests; release build with R8; on device: `Migration2To3Test` 2, `DaoV3Test` 5, `NavigationTest` 3). Legend: ⬜ stub · 🟡 partial · ✅ works and tested · ⛔ broken · ⏸ disabled (full legend in the root `CLAUDE.md`).

| Module (package) | Purpose | Depends on | Status | Tests | Next phase | Details |
|---|---|---|---|---|---|---|
| `backend/contact/domain` | `Contact` model, `ConnectionStatus` calculation, `ContactRules` | — | ✅ | `ContactTest` (11) | 5 | [contact-domain](modules/contact-domain.md) |
| `backend/contact/data` | Room: `ContactEntity`, `ContactDao` (+ `observeAll` LiveData), `ContactMapper` | domain, interaction/data | ✅ | `ContactMapperTest` (2), `DaoV3Test` (device) | 5 | [contact-data](modules/contact-data.md) |
| `backend/repository` | `ContactRepository` (`observeAll`, `createContact` with first interaction), `WriteRunner` | data, domain | ✅ | `ContactRepositoryTest` (8) | 5 | [repository](modules/repository.md) |
| `backend/database` | Room DB v3, `Migration2To3`, converters | contact/interaction/note/channel data | ✅ | `RoomTypeConverterTest` (2), `InteractionHistoryParserTest` (5), `Migration2To3Test` (device) | — | [database](modules/database.md) |
| `backend` (`KEEP_THEM_APP`) | Application, holds `AppContainer` | di | 🟡 | none | 10 | [app](modules/app.md) |
| `di` | `AppContainer` (manual DI), `ViewModelFactory` | database, repository, interaction, note, channel, usecase, screens (ViewModels) | 🟡 | none | 5 | [di](modules/di.md) |
| `usecase` | `CreateContactUseCase` (+ channels/notes), `UpdateContactUseCase`, `LogInteractionUseCase`, `SaveNoteUseCase`, `ContactInputValidator`, `DailyQuotaUseCase` (Home day quota, ADR-22) | repository, domains | ✅ | 7 test classes (39) | 6 | [usecase](modules/usecase.md) |
| `frontend/activity_main` | `MainActivity` (nav host), `PagerFragment` (`ViewPager2`), `HomeFragment` (day quota of up to 3), `MainViewModel`, dynamic greeting | di, domain, usecase, helpers, all screens, navigation | ✅ | `HomeStateTest` (12), `MainViewModelTest` (6), `HomeTextsTest` (6), `NavigationTest` (device, 3, not run yet) | — | [screen-main](modules/screen-main.md) |
| `frontend/activity_add_contact` | Add contact form with channel handles and notes (`nav_graph` destination) | di, usecase, navigation | 🟡 works, no form ViewModel | `CreateContactExtrasTest`, `NavigationTest` (device) | — | [screen-add-contact](modules/screen-add-contact.md) |
| `frontend/activity_contacts` | `ContactsFragment` (page 2: "+", status counters, list most urgent first, row → contact screen), `ContactsViewModel`, `ListAdapter` | di, domain, helpers, activity_main, contact_detail | ✅ | `ContactsViewModelTest` (5) | 9 | [screen-contacts](modules/screen-contacts.md) |
| `backend/note` | Notes with `contact_id`; UI on the contact screen; reminders | contact/data, repository | ✅ | `DaoV3Test` (device), `SaveNoteUseCaseTest` (4) | — | [notes](modules/notes.md) |
| `backend/interaction` | Interaction history, `recordInteraction` in one transaction | contact/data, channel/domain, repository | ✅ | `DaoV3Test`, `Migration2To3Test` (device), `LogInteractionUseCaseTest` (4) | 9 | [interaction](modules/interaction.md) |
| `backend/channel` | `ContactChannel` (type + handle), `ChannelType`, `ChannelLinks` (URIs for intents) | contact/data, repository | ✅ | `DaoV3Test` (device), `CreateContactExtrasTest`, `ChannelLinksTest` (6) | 8 | [channel](modules/channel.md) |
| `frontend/contact_detail` | Contact screen: status, "I contacted them", channels, notes, history, edit/delete | di, usecase, domains, helpers | ✅ | `ContactDetailViewModelTest` (3) | 6 | [contact-detail](modules/contact-detail.md) |
| `reminders` | WorkManager: cooling check (6/12/24 h from settings), note reminders, notifications with deep link | contact/data, database, note/domain, navigation | 🟡 workers untested | `CoolingDetectorTest` (5), `ReminderSchedulerTest` (2) | — | [reminders](modules/reminders.md) |
| `frontend/activity_statistics`, `activity_settings`, `backend/AppSettings` | Statistics (by status, period, missing longest), settings (default limit, reminders on/off and period) | di, domain, reminders, helpers | ✅ | `StatisticsTest` (13), `StatisticsViewModelTest` (2) | — | [screens-stub](modules/screens-stub.md) |
| `frontend/helpers` | Status colour, text gradient | domain | 🟡 single status→colour map; NPE on null status | `ConnectionStatusColorHelperTest` (1) | — | [helpers](modules/helpers.md) |

"Next phase" is the nearest phase that changes the module; the full plan is in the card. Dependency graph: [ARCHITECTURE.md](ARCHITECTURE.md#module-graph). Libraries: [LIBRARIES.md](LIBRARIES.md). Where code paints UI: [design/ui-audit.md](design/ui-audit.md).

## Planned modules

| Module | Purpose | Phase |
|---|---|---|
| `:telegram` | TDLib behind `MessengerActivitySource` | 8 |

## Deleted

| Module | When | Phase | Where the logic went |
|---|---|---|---|
| `backend/entities` (`Note`, `NoteDao`) | 2026-10-24 | 3 | `backend/note` with `contact_id` |
| `frontend/notes` (`NoteAdapter`, `AddNoteFragment`, `EditNoteFragment`, commented out) | 2026-10-24 | 5 | notes on the contact screen ([notes](modules/notes.md), ADR-17) |
| `actions` | 2026-10-24 | 4 | `nav_graph.xml`, `PagerFragment.showPage`, click listeners in fragments ([actions](modules/actions.md)) |

## Maintenance rules

- A module is a feature or a layer, not necessarily one package. A screen's ViewModel is described in that screen's card (no separate row).
- The row and the card are updated right after the module's code changes, not at the end of the phase.
- Status ✅ only when the "Tests" column is not "none".
- New module = a row here + a card from [templates/module.md](templates/module.md). Existing cards are brought to the template on their first edit.
- A package moved (e.g. screens → fragments in phase 4) — change the "Packages:" line in the card; the card name stays.
- A deleted module moves to "Deleted" with date and phase; the card stays, marked "deleted".
