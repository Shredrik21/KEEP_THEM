# frontend/activity_statistics, activity_settings

**Packages:** `frontend/activity_statistics/`, `frontend/activity_settings/` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** statistics and settings screens.

## Files
| File | What it does |
|---|---|
| `activity_statistics/StatisticsFragment.java` | Statistics page; `public StatisticsFragment()` → `super(R.layout.fragment_statistics)`, no logic |
| `activity_statistics/StatisticsActivity.java` | temporary host: puts `StatisticsFragment` into `android.R.id.content` (only when `savedInstanceState == null`) |
| `activity_settings/SettingsFragment.java` | Settings page; `public SettingsFragment()` → `super(R.layout.fragment_settings)`, no logic |
| `activity_settings/SettingsActivity.java` | temporary host for `SettingsFragment`, same as above |
| `res/layout/fragment_statistics.xml`, `fragment_settings.xml` | centred stub text 24sp: `@string/statistics_stub_message`, `@string/settings_stub_message` |

**State:** stubs. Both screens are fragments with empty public constructors (phase 4, part B); the Activities only host them until the ViewPager2 host of part C. Part C removes both Activities and their manifest entries.
**Paints UI:** no code painting; only the stub text from layouts (see `docs/design/ui-registry.md`, phase 4b).
**Tests:** none (no logic). A page test belongs to part C (Espresso swipes; `fragment-testing` is a gradle change of part C).
**Plans:** phase 4C — pages of `PagerFragment`; phase 9 — distribution by status and "forgotten" contacts; settings for default limit and reminders.
**Verified against code:** 2026-10-24, phase 4 part B. Status is in [MODULES.md](../MODULES.md).
