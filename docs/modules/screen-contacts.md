# frontend/activity_contacts — contact list with status stripes

**Packages:** `app/src/main/java/com/example/keepthem/frontend/activity_contacts/`
**Purpose:** Contacts page: header with an add button, status counters and the list of contacts from the DB, most urgent first, each row marked by a status stripe and "status · days left".
**Files:** `ContactsFragment` (public no-arg constructor, layout `fragment_contacts.xml`; in `onViewCreated` gets a fragment-scoped `ContactsViewModel`, observes list and counters with `getViewLifecycleOwner()`, shows `contacts_empty_text` when the list is empty, "+" navigates `action_pager_to_addContact`), `ContactsViewModel` (`getContacts()` sorted by `daysLeft` then name case-insensitive, `getStatusCounts()` via `activity_main.StatusCounts`), `ContactListItem` (immutable row: id, name, status, daysLeft), `ContactAdapter` (`ListAdapter` + `DiffUtil`, `OnContactClick` → `ContactsFragment` navigates to `contactDetail`); layouts `fragment_contacts.xml` (root id `contacts_fragment_underlay`: title, `contacts_add_contact_button`, four `status_indicator_contacts_activity` counters, RecyclerView, empty text), `contact_item.xml` (card `drawable/contact_item_background`: stripe `contact_status_accent` 4dp + name + `contact_status_text`).
**Public API:** `new ContactsFragment()` — the Contacts page; `ContactsViewModel.getContacts()`, `getStatusCounts()`.
**Depends on:** di, contact/domain (`getDaysLeft`, `getConnectionStatus`), helpers, activity_main (`StatusCounts`, `StatusCircleHelper`), contact_detail (args); androidx.fragment, androidx.lifecycle, recyclerview, navigation.
**Used by:** `PagerFragment` (page 2; "Contacts" button on Home or a swipe).
**Invariants:** each row's status and days left are computed once per update with one `now`; `DiffUtil` compares items by `id`, contents by `equals` (all displayed fields).
**Tests:** `frontend/activity_contacts/ContactsViewModelTest` (5): mapping with status at fixed `now`, null → empty list, most urgent first then by name, counts per status, row `equals`/`hashCode`.
**Paints UI:** `ContactAdapter.ContactViewHolder.bind` paints the 4dp stripe `contact_status_accent` with `setBackgroundColor` from `ConnectionStatusColorHelper.of` (scale from `design/tokens.md`); `ContactsFragment.renderStatusCounts` → `StatusCircleHelper.doCircle` tints the counter circles. See [ui-registry](../design/ui-registry.md).
**Problems:** the status label switch is duplicated in `ContactAdapter`, `ContactDetailFragment` and `StatisticsFragment`.
**Plans:** —
**Verified against code:** 2026-10-24, phase 11
