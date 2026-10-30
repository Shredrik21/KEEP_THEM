# frontend/activity_add_contact — add contact form

**Packages:** `app/src/main/java/com/example/keepthem/frontend/activity_add_contact/`
**Purpose:** fragment for adding a contact on top of the main screen (name, day limit).
**Files:** `AddContactFragment` (form; channel cards "Звонок/Telegram/VK" open a dialog for a handle, "+ Добавить заметку" opens a dialog for a note title; pending handles and notes are kept in the fragment and in `onSaveInstanceState`); layout `fragment_add_contact.xml`.
**Public API:** —
**Depends on:** di (`AppContainer.createContactUseCase()`), usecase (`CreateContactUseCase.Listener`), androidx.navigation (`NavHostFragment.findNavController(this).popBackStack()` on save and on the return button).
**Used by:** `nav_graph.xml` destination `addContact`, opened from Home ("Add contact", action `action_pager_to_addContact`); full screen over the pager.
**Invariants:** after a successful save the fragment closes; the list and counters are updated by Room `LiveData`.
**Tests:** none (save logic covered by `CreateContactUseCaseTest`).
**Paints UI:** W sheet (29.10): `add_contact_ring` takes the initial of the typed name (`StatusRingView.setInitial`), pinned main button; success toast `R.string.contact_created_message`; `renderSummaries` shows `connect_with_text_view` ("Связать с: …", `VISIBLE`/`GONE`) and the note list in `empty_notes_text_view`. See [ui-registry](../design/ui-registry.md).
**Problems:** the use case is called from the fragment directly, without a form ViewModel; `notes_recycler_view` in the layout is unused (pending notes are shown as text in `empty_notes_text_view`).
**Plans:** Planned redesign (postponed ⏸, not in any phase until the developer says so): see [design/add-contact.md](../design/add-contact.md).
**Verified against code:** 2026-10-30, form rework («Кто это?» with no autofill, «Хочу общаться» chips «Раз в неделю…», «Последний разговор»; channel chips open `AddChannelSheet.edit(..., emptyRemoves)`; notes go through `NoteSheet` with reminders and show as cards `NoteSheet.card`, tap edits; `CreateContactUseCase.NoteDraft`); 2026-10-29, fixes 29.10 (W look, no "Отмена", theme `ThemeOverlay.KeepThem.NewContactSheet`); 2026-10-25, iteration D ("Когда общались?" chips → CreateContactUseCase lastTalkAt / LAST_TALK_UNKNOWN; messages via Feedback)
