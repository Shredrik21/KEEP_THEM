# frontend/activity_main — main screen with status counters

**Packages:** `app/src/main/java/com/example/keepthem/frontend/activity_main/`
**Purpose:** app host and Home page: `MainActivity` holds the `NavHostFragment`; `PagerFragment` pages Home → Contacts → Statistics → Settings; Home shows logo, 4 status counters, greeting and menu buttons.
**Files:** `MainActivity` (`setContentView(activity_main)`: `NavHostFragment` with `nav_graph.xml`; asks `POST_NOTIFICATIONS` once on API 33+), `PagerFragment` (`ViewPager2` + `FragmentStateAdapter`, `PAGE_*` constants, `showPage(int)`, `OnBackPressedCallback` "not Home → Home"), `HomeFragment` (observes fragment-scoped `MainViewModel`, draws circles, buttons → `showPage` / `navigate(action_pager_to_addContact)`), `MainViewModel`, `StatusCounts`, `StatusCircleHelper`, `WelcomeMessageHelper` (sets the greeting; ignores a null view), `WelcomeMessages` (picks the greeting: no contacts → invite, COLD count, CHILLY count, else "all good" with a morning variant before 12:00); layouts `activity_main.xml` (nav host), `fragment_pager.xml`, `fragment_home.xml` (former `activity_main.xml`, root id `home`); graph `res/navigation/nav_graph.xml`.
**Public API:** `PagerFragment.showPage(int)`, `PagerFragment.PAGE_HOME/CONTACTS/STATISTICS/SETTINGS`; `MainViewModel.getStatusCounts()`; `StatusCounts.of(contacts, now)`, `StatusCounts.empty()`, `StatusCounts.get(status)`.
**Depends on:** di, contact/domain, helpers, all page fragments, AddContactFragment (graph); androidx.navigation, viewpager2, lifecycle.
**Used by:** launcher (manifest) → `MainActivity`.
**Invariants:** counters are recomputed on every change of the `contacts` table; `now` is taken from `LongSupplier` at recompute time; until the first data the circles show 0.
**Tests:** `frontend/activity_main/MainViewModelTest` (4), `WelcomeMessagesTest` (4); on device `NavigationTest` (3): swipe through pages, menu button + Back → Home, AddContact + Back.
**Paints UI:** `HomeFragment.renderStatusCircle` passes the status to `StatusCircleHelper.doCircle(view, status, count)`, which tints the circle with `ConnectionStatusColorHelper.of(status)` (single source, `design/tokens.md`); `HomeFragment.onViewCreated` applies text gradients to the logo and 4 buttons. See [ui-audit](../design/ui-audit.md).
**Problems:** statuses and greeting are not recomputed as time passes without data changes (screen left open).
**Plans:** —
**Tabs (phase 14):** `PagerFragment` attaches a `TabLayout` (`R.id.tabs`, style `Widget.KeepThem.TabLayout`) above the `ViewPager2` with `TabLayoutMediator`; first launch shows a one-time 24dp `fakeDrag` hint (prefs `pager`/`swipe_hint_shown`); Home status counters open Contacts.
**Insets:** `PagerFragment#keepTabsBelowSystemBars` pads the floating tabs by `systemBars|displayCutout` and pads every page but Home by the tabs' height (original padding kept in tag `R.id.pager`); `HomeFragment#keepLogoBelow(tabsHeight)` keeps the logo at 90dp or 8dp under the tabs.
**Verified against code:** 2026-10-25, iteration A (`MainActivity` enables edge-to-edge with dark transparent bars; `PagerFragment` pads pages but Home by the navigation bar inset)
