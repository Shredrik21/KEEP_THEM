# backend/database

**Packages:** `backend/database/` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** Room database `keep_them_database` and its migrations.
**Files:** `KEEP_THEM_DATABASE` (v3: `ContactEntity`, `InteractionEntity`, `NoteEntity`, `ContactChannelEntity`; `exportSchema = true`), `Migration2To3` (hand-written v2 → v3), `InteractionHistoryParser` (package-private, reads v2 JSON history for the migration), `RoomTypeConverter` (UUID ↔ String). Schemas: `app/schemas/com.example.keepthem.backend.database.KEEP_THEM_DATABASE/{2,3}.json`.
**Public API:** `KEEP_THEM_DATABASE.getInstance(Context)`, `NAME`; DAO getters `contactDao`, `interactionDao`, `noteDao`, `contactChannelDao`.
**Depends on:** contact/data, interaction/data, note/data, channel/data; Room 2.7.2, Gson (migration only).
**Used by:** di (`AppContainer`).
**Invariants:** no `fallbackToDestructiveMigration`; every schema change = new version + hand-written `Migration` + migration test + exported JSON. `Migration2To3` rebuilds `contacts` without `interaction_checker`, moves history into `interactions` (numeric item → timestamp, text → comment at `last_interaction`, broken/empty JSON → one entry at `last_interaction`), drops a leftover `notes` table, creates `notes` and `contact_channels`. Its CREATE statements are copied from `3.json`.
**Tests:** JVM: `RoomTypeConverterTest` (2), `InteractionHistoryParserTest` (5). On device (`androidTest`): `Migration2To3Test` (2, `MigrationTestHelper` from `2.json`: history moved, column dropped, cascade works), `DaoV3Test` (5, in-memory Room). Run: `./gradlew :app:testDebugUnitTest`; on phone `adb shell am instrument -w -e package com.example.keepthem.backend.database com.example.keepthem.test/androidx.test.runner.AndroidJUnitRunner` (avoids `connectedAndroidTest`, which uninstalls the app and its data).
**Paints UI:** —
**Problems:** field `instance` is public; the UUID converter returns null for a `@NonNull` key on error; the "invalid UUID" branch is untested on the JVM (`android.util.Log`).
**Plans:** next schema change — `Migration3To4` by the same rules.
**Verified against code:** 2026-10-24, phase 3. Status is in [MODULES.md](../MODULES.md).
