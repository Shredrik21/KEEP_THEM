# frontend/activity_add_contact — add contact form

**Packages:** `app/src/main/java/com/example/keepthem/frontend/activity_add_contact/`
**Purpose:** fragment for adding a contact on top of the main screen (name, day limit).
**Files:** `AddContactFragment`; layout `fragment_add_contact.xml`.
**Public API:** —
**Depends on:** di (`AppContainer.createContactUseCase()`), usecase (`CreateContactUseCase.Listener`), actions (`FragmentBackAction`, `ActionBinder`); containers from `activity_main.xml`.
**Used by:** `MainActivity` ("Add contact" button).
**Invariants:** after a successful save the fragment closes; the list and counters are updated by Room `LiveData`.
**Tests:** none (save logic covered by `CreateContactUseCaseTest`).
**Paints UI:** success toast `R.string.contact_created_message` ("Контакт добавлен") in `AddContactFragment#onCreated`. See [ui-audit](../design/ui-audit.md).
**Problems:** the use case is called from the fragment directly, without a form ViewModel; system Back does not return to the main screen; `FragmentBackAction` setup is duplicated; "Notes" and "Link with" blocks in the layout are not wired.
**Plans:** phase 4 — fragment in Navigation, form ViewModel; phase 5d — notes and channels in the form. Planned redesign (postponed ⏸, not in any phase until the developer says so): see [design/add-contact.md](../design/add-contact.md) — BottomSheet over a blurred main screen instead of `GONE`, one column, limit chips.
**Verified against code:** 2026-10-23, phase 2.5
