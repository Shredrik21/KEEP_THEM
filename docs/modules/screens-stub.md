# frontend/activity_statistics, activity_settings — Statistics and Settings pages

<!-- No status here: it lives only in docs/MODULES.md. Card name kept from the stub era (MODULES rule). Language: English (ADR-12). -->
**Packages:** `frontend/activity_statistics/`, `frontend/activity_settings/`, plus `backend/AppSettings` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** pages 3 and 4 of `PagerFragment`: statistics over contacts; settings for the default day limit and reminders.
**Files:** `activity_statistics/Statistics` (immutable snapshot: total, `StatusCounts`, contacted in the last 7 and 30 days by `lastInteraction`, top 5 COLD contacts by overdue days), `StatisticsViewModel` (`LiveData<Statistics>` from `observeAll`, created by `ViewModelFactory`), `StatisticsFragment` (renders rows with style `DetailRow`; status rows coloured by `ConnectionStatusColorHelper`); `activity_settings/SettingsFragment` (default limit with validation through `ContactInputValidator`, reminders switch, period 6/12/24 h → `ReminderScheduler.schedulePeriodic(…, replace=true)` or `cancelPeriodic`); `backend/AppSettings` (SharedPreferences `app`: default limit, 14 days); layouts `fragment_statistics.xml`, `fragment_settings.xml` (titles `statistics_stub_message` = «Статистика», `settings_stub_message` = «Настройки»).
**Public API:** `Statistics.of(contacts, now)`; `AppSettings.of(context).getDefaultThresholdDays()/setDefaultThresholdDays(int)`.
**Depends on:** di, contact/domain, screen-main (`StatusCounts`), helpers, reminders (`ReminderSettings`, `ReminderScheduler`), usecase (`ContactInputValidator`).
**Used by:** `PagerFragment` (pages 3–4); `AddContactFragment` prefills the limit from `AppSettings`.
**Invariants:** statistics are recomputed on every change of `contacts`; "contacted over a period" counts contacts by their latest interaction, not interaction events.
**Tests:** `frontend/activity_statistics/StatisticsTest` (3); `NavigationTest` (device) still finds the page titles.
**Paints UI:** `StatisticsFragment.render` colours status rows with `ConnectionStatusColorHelper.of(status)`; see `docs/design/ui-registry.md`.
**Problems:** no charts (text rows only); "over a period" ignores older interactions of the same contact.
**Plans:** charts and interaction counts from the `interactions` table after MVP.
**Verified against code:** 2026-10-24, phase 9
