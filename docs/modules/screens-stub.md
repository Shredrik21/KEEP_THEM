# frontend/activity_statistics, activity_settings — Statistics and Settings pages

<!-- No status here: it lives only in docs/MODULES.md. Card name kept from the stub era (MODULES rule). Language: English (ADR-12). -->
**Packages:** `frontend/activity_statistics/`, `frontend/activity_settings/`, plus `backend/AppSettings` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** pages 3 and 4 of `PagerFragment`: statistics over contacts; settings for the default day limit and reminders.
**Files:** `activity_statistics/Statistics` (immutable snapshot from contacts and interactions: total, `StatusCounts`, `inTouchPercent` (not COLD), interactions in the last 7/30 days, `weekly` per week for 8 weeks, interactions by channel for 30 days and without channel, `coolingSoon` (≤3 days left, top 5), `missingLongest` (top 5 COLD by overdue days)), `StatisticsViewModel` (`MediatorLiveData` over `observeAll` and `InteractionRepository.observeSince(now − 8 weeks)`), `StatisticsFragment` (cards), `StatusBarView` (segmented status bar on Canvas), `WeeklyBarsView` (weekly columns on Canvas); resources `values/statistics.xml` (strings `stats_*`, styles `StatsCard*`), `drawable/statistics_card.xml`, `statistics_dot.xml`; layouts `fragment_statistics.xml`, `fragment_settings.xml` (titles `statistics_stub_message` = «Статистика», `settings_stub_message` = «Настройки»).
**Public API:** `Statistics.of(contacts, interactions, now)`; `AppSettings.of(context).getDefaultThresholdDays()/setDefaultThresholdDays(int)`.
**Depends on:** di, contact/domain, screen-main (`StatusCounts`), helpers, reminders (`ReminderSettings`, `ReminderScheduler`), usecase (`ContactInputValidator`).
**Used by:** `PagerFragment` (pages 3–4); `AddContactFragment` prefills the limit from `AppSettings`.
**Invariants:** statistics are recomputed on every change of `contacts` or `interactions`; activity counts interaction events (the interaction written on contact creation counts too, as "no channel").
**Tests:** `frontend/activity_statistics/StatisticsTest` (5); `NavigationTest` (device) still finds the page titles.
**Paints UI:** `StatisticsFragment.render` (legend dots and value colours), `StatusBarView.onDraw` (status colours from `ConnectionStatusColorHelper`), `WeeklyBarsView.onDraw` (gradient `hot_orange → neon_pink`, `brand_violet`, `inactive_gray`); see `docs/design/ui-registry.md`.
**Problems:** no charts (text rows only); "over a period" ignores older interactions of the same contact.
**Plans:** charts and interaction counts from the `interactions` table after MVP.
**Verified against code:** 2026-10-25, iteration C (Statistics.percentages largest remainder, coolingSoon = WARM, WeeklyBarsView colours by age; Settings: reminder time with MaterialTimePicker, ReminderScheduler.scheduleDaily/delayUntilDaily, ReminderSettings.reminderMinutes)
