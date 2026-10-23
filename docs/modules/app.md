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
**Plans:** phase 10 — rename together with packages (and the manifest).
**Verified against code:** 2026-10-23, phase 2
