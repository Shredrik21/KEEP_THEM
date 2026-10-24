# frontend/activity_contacts — contact list with status stripes

**Packages:** `app/src/main/java/com/example/keepthem/frontend/activity_contacts/`
**Purpose:** list of contacts from the DB, each row marked by a status stripe.
**Files:** `ContactsFragment` (public no-arg constructor, layout `fragment_contacts.xml`; in `onViewCreated` gets a fragment-scoped `ContactsViewModel`, observes it with `getViewLifecycleOwner()` and passes the list to the adapter), `ContactsActivity` (temporary host: puts `ContactsFragment` into `android.R.id.content`; deleted in phase 4 part C), `ContactsViewModel` (`LiveData<List<ContactListItem>>`), `ContactListItem` (immutable row: id, name, status), `ContactAdapter` (`ListAdapter` + `DiffUtil`); layouts `fragment_contacts.xml` (was `activity_contacts.xml`, root id `contacts_fragment_underlay`), `contact_item.xml` (row: status stripe `contact_status_accent` 4dp + name).
**Public API:** `new ContactsFragment()` — the Contacts page; `ContactsViewModel.getContacts()`.
**Depends on:** di, contact/domain, helpers; androidx.fragment, androidx.lifecycle, recyclerview.
**Used by:** `MainActivity` ("Contacts" button opens `ContactsActivity`, which hosts `ContactsFragment`); from phase 4 part C — page 2 of `PagerFragment`.
**Invariants:** each row's status is computed once per update with one `now`; `DiffUtil` compares items by `id`, contents by `equals` (all displayed fields).
**Tests:** `frontend/activity_contacts/ContactsViewModelTest` (3): mapping with status at fixed `now`, null → empty list, row `equals`/`hashCode`.
**Paints UI:** `ContactAdapter.ContactViewHolder.bind` paints only the 4dp stripe `contact_status_accent` on the left of the row with `setBackgroundColor` from `ConnectionStatusColorHelper.of` (scale from `design/tokens.md`); the row itself keeps the screen background, name in `primary_text`. See [ui-registry](../design/ui-registry.md).
**Problems:** status counters in the layout are not filled; the "add" button is not handled; `status_indicator_contacts_activity.xml` is unused; order is as Room returns it (no sorting).
**Plans:** phase 4 part C — page of `PagerFragment`, delete `ContactsActivity`; phase 5 — open the contact screen, sorting.
**Verified against code:** 2026-10-24, phase 4 part A
