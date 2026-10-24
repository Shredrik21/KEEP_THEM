# backend (KEEP_THEM_APP) — Application class, holds AppContainer

**Packages:** `app/src/main/java/com/example/keepthem/backend/` (only `KEEP_THEM_APP`)
**Purpose:** Application class: creates `AppContainer` in `onCreate` and exposes it via `getContainer()`.
**Files:** `KEEP_THEM_APP`.
**Public API:** `KEEP_THEM_APP.getContainer()` — the dependency container (usually via `AppContainer.from(context)`).
**Depends on:** di.
**Used by:** manifest (`android:name`), `AppContainer.from`.
**Invariants:** no static fields; the container is created once per process.
**Tests:** none (one line of wiring).
**Problems:** class name breaks Java convention (`KEEP_THEM_APP`).
**Plans:** after MVP (postponed, needs the developer): own `applicationId` instead of `com.example.keepthem` (a new id installs as a separate app, data on the phone would not move), release signing, app icon, publishing and languages. See STATUS "Отложено".
**Verified against code:** 2026-10-24, phase 10 (`KEEP_THEM_APP.onCreate` also creates the reminder channel and enqueues the cooling check, phase 6)
