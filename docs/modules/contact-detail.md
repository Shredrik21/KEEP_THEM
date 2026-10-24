# frontend/contact_detail — contact screen

<!-- No status here: it lives only in docs/MODULES.md. Language: English (ADR-12). -->
**Packages:** `app/src/main/java/com/example/keepthem/frontend/contact_detail/`
**Purpose:** one contact: name, status and days left, "I contacted them" with an optional comment, channels (tap opens the app; on return "Получилось поговорить?" logs the interaction with that channel; MEET asks right away), notes (add, edit by tap, delete by long tap, "Напомнить" picks a date → reminder at 10:00), history, edit name and limit, delete with confirmation.
**Files:** `ContactDetailFragment` (nav_graph destination `contactDetail`, argument `contactId` as string, `args(UUID)` builds the bundle; rows are `TextView`s with style `DetailRow` added to `LinearLayout`s), `ChannelLauncher` (starts `ACTION_DIAL`/`ACTION_VIEW` from `ChannelLinks`, falls back to the web link, `false` when no app), `ContactDetailViewModel` (`Header` = contact + status + days left, recomputed on every `contacts` change; history, notes, channels as `LiveData` from the repositories); layout `fragment_contact_detail.xml`; styles `values/styles.xml` (`DetailSectionTitle`, `DetailRow`).
**Public API:** `ContactDetailFragment.ARG_CONTACT_ID`, `args(UUID)`, `channelLabel(ChannelType)` (string id of a channel name, also used by the add form).
**Depends on:** di (`contactDetailViewModelFactory`, use cases), usecase (`LogInteractionUseCase`, `SaveNoteUseCase`, `UpdateContactUseCase`), contact/domain, interaction, note, channel, helpers (`ConnectionStatusColorHelper`); androidx.navigation, lifecycle.
**Used by:** `ContactsFragment` (row tap → `action_pager_to_contactDetail`).
**Invariants:** the header is null once the contact is deleted (the screen then shows the last state until it closes); edit fields are filled only once, so typing is not overwritten by live updates.
**Tests:** `frontend/contact_detail/ContactDetailViewModelTest` (3): header by id with status and days left, null after delete, cold contact has 0 days.
**Paints UI:** `ContactDetailFragment.renderHeader` paints the 4dp `detail_status_accent` with `ConnectionStatusColorHelper.of(status)` and writes the status label + days left; see `docs/design/ui-registry.md`.
**Problems:** lists are rebuilt by hand on each change (fine for tens of rows, not for hundreds); the "did you talk?" question relies on `onResume` after the channel app, so it also appears if the user comes back without talking (answer "Нет"); no Espresso test.
**Plans:** adding/removing channels here; phase 9 — statistics over history.
**Verified against code:** 2026-10-24, phase 7
