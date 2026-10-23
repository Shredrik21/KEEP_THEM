# External libraries

> From `app/build.gradle` and `gradle/libs.versions.toml`, verified 2026-10-23, phase 2.

| Library | Used in | Note |
|---|---|---|
| Room 2.6.1 | contact/data, database, entities | schema not exported |
| Gson 2.10.1 | `RoomTypeConverter` | outside `libs.versions.toml` |
| AppCompat, Fragment, RecyclerView, ConstraintLayout, Material 1.14.0 | frontend, actions | |
| `tdlib-jna-android:1.2.0` | unused | phase 8 |
| lifecycle 2.11.0 (livedata/viewmodel/runtime) | `MainViewModel`, `ContactsViewModel`, `ContactRepository.observeAll` (`Transformations.map`), `ContactDao.observeAll`, `di` | `-ktx` artifacts, called from Java without Kotlin extensions |
| kotlinx-coroutines 1.9.0 | unused | |
| `androidx.arch.core:core-testing` 2.2.0 (test) | `InstantTaskExecutorRule` in ViewModel and repository tests | added in phase 2 |
| `testOptions.unitTests.returnDefaultValues = true` | JVM use case tests | `android.util.Log` returns defaults in tests instead of throwing |
| CardView 1.0.0 | layouts `fragment_add_contact.xml`, `note_item.xml` | declared in `libs.versions.toml` in 0b |
| Gradle wrapper 9.6.1 | build | `distributionUrl` over https, `networkTimeout=60000` (10 s was not enough to download) |
