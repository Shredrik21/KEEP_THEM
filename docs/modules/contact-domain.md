# backend/contact/domain

**Packages:** `backend/contact/domain/` (from `app/src/main/java/com/example/keepthem/`)
**Purpose:** contact domain model and the connection "temperature" calculation.
**Files:** `Contact`, `ConnectionStatus` (HOT/WARM/CHILLY/COLD), `ContactRules` (name 2–100, limit 1–365 days).
**Depends on:** nothing (plain Java).
**How it works:** `getConnectionStatus(now)` by the remaining share of the limit: ≥80% HOT, ≥40% WARM, >0 CHILLY, otherwise COLD. The object is immutable, `create(...)` generates a UUID.
**Problems:** the constructor does not check the upper limit bound or name length; TODO about VK/call/Telegram channels.
**Tests:** `ContactTest` (13): 80/40/0 % bounds, constructor, history copy, unique UUID.
**Plans:** upper-bound checks in the constructor — when working on the contact form (phase 5).
**Verified against code:** 2026-10-23, phase 1. Status is in [MODULES.md](../MODULES.md).
