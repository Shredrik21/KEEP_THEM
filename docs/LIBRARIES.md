# External libraries

> From `app/build.gradle` and `gradle/libs.versions.toml`, verified 2026-10-24, phase 10.

| Library | Used in | Note |
|---|---|---|
| Room 2.7.2 | contact/data, interaction, note, channel, database | schema exported to `app/schemas/` (upgraded from 2.6.1 in phase 3) |
| `androidx.room:room-testing` 2.7.2 (androidTest) | `Migration2To3Test` (`MigrationTestHelper`) | added in phase 3 |
| Gson 2.10.1 | `InteractionHistoryParser` (migration 2→3 only) | outside `libs.versions.toml` |
| AppCompat, Fragment, RecyclerView, ConstraintLayout, Material 1.14.0 | frontend | |
| Navigation 2.9.0 (`navigation-fragment`, `navigation-ui`) | `MainActivity` nav host, `nav_graph.xml`, `HomeFragment`, `AddContactFragment` | added in phase 4 (ADR-16); Safe Args not used yet |
| ViewPager2 1.1.0 | `PagerFragment` | added in phase 4 |
| WorkManager 2.10.0 (`work-runtime`) | `reminders` (`CoolingCheckWorker`, `NoteReminderWorker`, `ReminderScheduler`) | added in phase 6 (ADR-18) |
| `tdlib-jna-android:1.2.0` | unused | phase 8 |
| lifecycle 2.11.0 (livedata/viewmodel/runtime) | `MainViewModel`, `ContactsViewModel`, `ContactRepository.observeAll` (`Transformations.map`), `ContactDao.observeAll`, `di` | `-ktx` artifacts, called from Java without Kotlin extensions |
| kotlinx-coroutines 1.9.0 | unused | |
| `androidx.arch.core:core-testing` 2.2.0 (test) | `InstantTaskExecutorRule` in ViewModel and repository tests; also androidTest since phase 3 | added in phase 2 |
| `testOptions.unitTests.returnDefaultValues = true` | JVM use case tests | `android.util.Log` returns defaults in tests instead of throwing |
| CardView 1.0.0 | layouts `fragment_add_contact.xml`, `note_item.xml` | declared in `libs.versions.toml` in 0b |
| Gradle wrapper 9.6.1 | build | `distributionUrl` over https, `networkTimeout=60000` (10 s was not enough to download) |

## Release build (phase 10)

- R8 is on for `release` (`optimization { enable true }` in `app/build.gradle`; AGP 9 needs `android.r8.gradual.support=true` in `gradle.properties`). `./gradlew :app:assembleRelease` gives `app-release-unsigned.apk` (no signing config yet).
- Keep rules: `app/src/main/keepRules/rules.keep` — fragments and workers by class name, Gson `TypeToken` + `Signature`, enums of the app, `-dontwarn` for the unused TDLib JNA wrapper. Room, WorkManager, Navigation, Lifecycle use their consumer rules.
