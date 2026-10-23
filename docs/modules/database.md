# backend/database

**Packages:** `backend/database/` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** Room database `keep_them_database`.
**Files:** `KEEP_THEM_DATABASE` (v2, only entity `ContactEntity`), `RoomTypeConverter` (list ↔ JSON via Gson, UUID ↔ String).
**Depends on:** contact/data; Room, Gson.
**Problems:** `fallbackToDestructiveMigration()` wipes data (TODO from 26.08.2026); schema not exported; field `instance` is public; the UUID converter returns null for a `@NonNull` key on error; `NoteDao` is not registered.
**Tests:** `RoomTypeConverterTest` (4): list ↔ JSON, null/empty string, UUID ↔ String. The "invalid UUID" branch is not tested on the JVM: it calls `android.util.Log`.
**Plans:** phase 3 — schema v3, hand-written migration, `exportSchema`.
**Verified against code:** 2026-10-23, phase 1. Status is in [MODULES.md](../MODULES.md).
