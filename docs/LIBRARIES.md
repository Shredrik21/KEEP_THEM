# Внешние библиотеки

> Из `app/build.gradle` и `gradle/libs.versions.toml`, сверено 2026-10-23.

| Библиотека | Где используется | Примечание |
|---|---|---|
| Room 2.6.1 | contact/data, database, entities | схема не экспортируется |
| Gson 2.10.1 | `RoomTypeConverter` | вне `libs.versions.toml` |
| AppCompat, Fragment, RecyclerView, ConstraintLayout, Material 1.14.0 | frontend, actions | |
| Material 1.9.0 | — | дубль, убрать в 0b |
| `tdlib-jna-android:1.2.0` | не используется | фаза 8 |
| kotlinx-coroutines, lifecycle (livedata/viewmodel/runtime) | не используются | понадобятся в фазе 2 |
| cardview | используется в макетах | не объявлен, добавить в 0b |
