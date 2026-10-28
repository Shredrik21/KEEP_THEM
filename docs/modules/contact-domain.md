# backend/contact/domain

**Packages:** `backend/contact/domain/` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** contact domain model and the connection "temperature" calculation.
**Files:** `Contact`, `ConnectionStatus` (HOT/WARM/CHILLY/COLD), `ContactRules` (name 2–100, limit 1–365 days).
**Depends on:** nothing (plain Java).
**How it works:** `getDaysLeft(now)` — whole days until the limit runs out, rounded up, 0 when over (used by the list and the contact screen). `getConnectionStatus(now)`: COLD once the limit is over; HOT for `ContactRules.hotDays(limit)` after the talk (a third of the limit in whole days, 1..7: 5 days → 2, a month → 7; Designer 2026-10-28); then WARM while ≥40% of the limit is left, then CHILLY. The object is immutable, `create(...)` generates a UUID. History is no longer part of `Contact` (phase 3): it lives in `interaction/`, `lastInteraction` is its cached newest timestamp.
**Problems:** the constructor does not check the upper limit bound or name length.
**Tests:** `ContactTest` (14): HOT for a third of the limit (1..7 days, 5-day and 1-day limits), 40/0 % bounds, constructor checks, unique UUID.
**Plans:** upper-bound checks in the constructor — when working on the contact form (phase 5).
**Verified against code:** 2026-10-28, redesign W thread 3 (HOT rule). Status is in [MODULES.md](../MODULES.md).
