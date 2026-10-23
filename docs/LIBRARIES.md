# Внешние библиотеки

> Из `app/build.gradle` и `gradle/libs.versions.toml`, сверено 2026-10-23.

| Библиотека | Где используется | Примечание |
|---|---|---|
| Room 2.6.1 | contact/data, database, entities | схема не экспортируется |
| Gson 2.10.1 | `RoomTypeConverter` | вне `libs.versions.toml` |
| AppCompat, Fragment, RecyclerView, ConstraintLayout, Material 1.14.0 | frontend, actions | |
| `tdlib-jna-android:1.2.0` | не используется | фаза 8 |
| kotlinx-coroutines, lifecycle (livedata/viewmodel/runtime) | не используются | понадобятся в фазе 2 |
| CardView 1.0.0 | макеты `fragment_add_contact.xml`, `note_item.xml` | объявлен в `libs.versions.toml` в 0b |
| Gradle wrapper 9.6.1 | сборка | `distributionUrl` по https, `networkTimeout=60000` (10 с не хватало для скачивания) |
