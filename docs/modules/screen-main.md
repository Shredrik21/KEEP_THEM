# frontend/activity_main — main screen with status counters

**Packages:** `app/src/main/java/com/example/keepthem/frontend/activity_main/`
**Purpose:** main screen: logo, 4 status counters from the DB, greeting, buttons "Contacts", "Add contact", "Statistics", "Settings".
**Files:** `MainActivity` (observes `MainViewModel`, draws circles), `MainViewModel` (`LiveData<StatusCounts>` from `observeAll`), `StatusCounts` (immutable counters per `ConnectionStatus`), `StatusCircleHelper`, `WelcomeMessageHelper`; layout `activity_main.xml`.
**Public API:** `MainViewModel.getStatusCounts()`; `StatusCounts.of(contacts, now)`, `StatusCounts.empty()`, `StatusCounts.get(status)`.
**Depends on:** di, contact/domain, actions, helpers, AddContactFragment, all Activities; androidx.lifecycle.
**Used by:** launcher (manifest).
**Invariants:** counters are recomputed on every change of the `contacts` table; `now` is taken from `LongSupplier` at recompute time; until the first data the circles show 0.
**Tests:** `frontend/activity_main/MainViewModelTest` (4): counting by status at fixed `now`, empty list, null, recompute on change.
**Paints UI:** `MainActivity.renderStatusCircle` passes the status to `StatusCircleHelper.doCircle(view, status, count)`, which tints the circle with `ConnectionStatusColorHelper.of(status)` (single source, `design/tokens.md`); `MainActivity.onCreate` applies text gradients to the logo and 4 buttons. See [ui-audit](../design/ui-audit.md).
**Problems:** statuses are not recomputed as time passes without data changes (screen left open); static greeting; TODO about Back; `WelcomeMessageHelper` has no null check.
**Plans:** phase 4 — fragment in Navigation; phase 9 — dynamic greetings.
**Verified against code:** 2026-10-23, phase 2
