# frontend/activity_contacts — contact list with status stripes

**Packages:** `app/src/main/java/com/example/keepthem/frontend/activity_contacts/`
**Purpose:** list of contacts from the DB, each row marked by a status stripe.
**Files:** `ContactsActivity` (observes `ContactsViewModel`, passes the list to the adapter), `ContactsViewModel` (`LiveData<List<ContactListItem>>`), `ContactListItem` (immutable row: id, name, status), `ContactAdapter` (`ListAdapter` + `DiffUtil`); layouts `activity_contacts.xml`, `contact_item.xml` (row: status stripe `contact_status_accent` 4dp + name).
**Public API:** `ContactsViewModel.getContacts()`.
**Depends on:** di, contact/domain, helpers; androidx.lifecycle, recyclerview.
**Used by:** `MainActivity` ("Contacts" button).
**Invariants:** each row's status is computed once per update with one `now`; `DiffUtil` compares items by `id`, contents by `equals` (all displayed fields).
**Tests:** `frontend/activity_contacts/ContactsViewModelTest` (3): mapping with status at fixed `now`, null → empty list, row `equals`/`hashCode`.
**Paints UI:** `ContactAdapter.ContactViewHolder.bind` paints only the 4dp stripe `contact_status_accent` on the left of the row with `setBackgroundColor` from `ConnectionStatusColorHelper.of` (scale from `design/tokens.md`); the row itself keeps the screen background, name in `primary_text`. See [ui-registry](../design/ui-registry.md).
**Problems:** status counters in the layout are not filled; the "add" button is not handled; `status_indicator_contacts_activity.xml` is unused; order is as Room returns it (no sorting).
**Plans:** phase 4 — fragment in Navigation; phase 5 — open the contact screen, sorting.
**Verified against code:** 2026-10-23, phase 2.5
