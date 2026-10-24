# Module registry

> Summary: what a module does, what it depends on, how ready it is. **Module status is stored only here**; cards do not repeat it. Details are in `modules/<module>.md`.
> Package root: `app/src/main/java/com/example/keepthem/`. Verified against code 2026-10-24, phase 3 (JVM: 51 tests; on device: `Migration2To3Test` 2, `DaoV3Test` 5). Legend: ⬜ stub · 🟡 partial · ✅ works and tested · ⛔ broken · ⏸ disabled (full legend in the root `CLAUDE.md`).

| Module (package) | Purpose | Depends on | Status | Tests | Next phase | Details |
|---|---|---|---|---|---|---|
| `backend/contact/domain` | `Contact` model, `ConnectionStatus` calculation, `ContactRules` | — | ✅ | `ContactTest` (11) | 5 | [contact-domain](modules/contact-domain.md) |
| `backend/contact/data` | Room: `ContactEntity`, `ContactDao` (+ `observeAll` LiveData), `ContactMapper` | domain, interaction/data | ✅ | `ContactMapperTest` (2), `DaoV3Test` (device) | 5 | [contact-data](modules/contact-data.md) |
| `backend/repository` | `ContactRepository` (`observeAll`, `createContact` with first interaction), `WriteRunner` | data, domain | ✅ | `ContactRepositoryTest` (8) | 5 | [repository](modules/repository.md) |
| `backend/database` | Room DB v3, `Migration2To3`, converters | contact/interaction/note/channel data | ✅ | `RoomTypeConverterTest` (2), `InteractionHistoryParserTest` (5), `Migration2To3Test` (device) | — | [database](modules/database.md) |
| `backend` (`KEEP_THEM_APP`) | Application, holds `AppContainer` | di | 🟡 | none | 10 | [app](modules/app.md) |
| `di` | `AppContainer` (manual DI), `ViewModelFactory` | database, repository, interaction, note, channel, usecase, screens (ViewModels) | 🟡 | none | 4 | [di](modules/di.md) |
| `usecase` | `CreateContactUseCase`, `ContactInputValidator` | repository, domain | ✅ | `CreateContactUseCaseTest` (3), `ContactInputValidatorTest` (11) | 5 | [usecase](modules/usecase.md) |
| `actions` | Click → navigation action | — | 🟡 removed in phase 4 | none | 4 | [actions](modules/actions.md) |
| `frontend/activity_main` | Main screen, `MainViewModel` (counters from DB) | di, domain, actions, helpers, all screens | ✅ | `MainViewModelTest` (4) | 4 | [screen-main](modules/screen-main.md) |
| `frontend/activity_add_contact` | Add contact form | di, usecase, actions | 🟡 saves to Room | none | 4 | [screen-add-contact](modules/screen-add-contact.md) |
| `frontend/activity_contacts` | Contact list, `ContactsViewModel`, `ListAdapter` | di, domain, helpers | ✅ | `ContactsViewModelTest` (3) | 4 | [screen-contacts](modules/screen-contacts.md) |
| `backend/note` + `frontend/notes` | Notes with `contact_id` (data layer); UI fragments | contact/data, repository | 🟡 data works, UI ⏸ commented out | `DaoV3Test` (device) | 5c | [notes](modules/notes.md) |
| `backend/interaction` | Interaction history (`interactions`), `InteractionRepository`, `recordInteraction` in one transaction | contact/data, channel/domain, repository | 🟡 no callers until phase 5 | `DaoV3Test`, `Migration2To3Test` (device) | 5b | [interaction](modules/interaction.md) |
| `backend/channel` | `ContactChannel` (type + handle), `ChannelType` | contact/data, repository | 🟡 no callers until phase 5 | `DaoV3Test` (device) | 5d | [channel](modules/channel.md) |
| `frontend/activity_statistics`, `activity_settings` | Statistics, settings | — | ⬜ empty | none | 4 | [screens-stub](modules/screens-stub.md) |
| `frontend/helpers` | Status colour, text gradient | domain | 🟡 single status→colour map; NPE on null status | `ConnectionStatusColorHelperTest` (1) | — | [helpers](modules/helpers.md) |

"Next phase" is the nearest phase that changes the module; the full plan is in the card. Dependency graph: [ARCHITECTURE.md](ARCHITECTURE.md#module-graph). Libraries: [LIBRARIES.md](LIBRARIES.md). Where code paints UI: [design/ui-audit.md](design/ui-audit.md).

## Planned modules

| Module | Purpose | Phase |
|---|---|---|
| contact screen | status, history, notes | 5 |
| `reminders` | WorkManager, notifications | 6 |
| `:telegram` | TDLib behind `MessengerActivitySource` | 8 |

## Deleted

| Module | When | Phase | Where the logic went |
|---|---|---|---|
| `backend/entities` (`Note`, `NoteDao`) | 2026-10-24 | 3 | `backend/note` with `contact_id` |

## Maintenance rules

- A module is a feature or a layer, not necessarily one package. A screen's ViewModel is described in that screen's card (no separate row).
- The row and the card are updated right after the module's code changes, not at the end of the phase.
- Status ✅ only when the "Tests" column is not "none".
- New module = a row here + a card from [templates/module.md](templates/module.md). Existing cards are brought to the template on their first edit.
- A package moved (e.g. screens → fragments in phase 4) — change the "Packages:" line in the card; the card name stays.
- A deleted module moves to "Deleted" with date and phase; the card stays, marked "deleted".
