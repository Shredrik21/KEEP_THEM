# frontend/helpers — shared UI utilities (status colour, text gradients)

**Packages:** `app/src/main/java/com/example/keepthem/frontend/helpers/`
**Purpose:** shared UI utilities.
**Files:** `ConnectionStatusColorHelper` (status → colour resource, the only such map in the app), `GradientTextHelper` (gradient on logo and button text).
**Public API:** `ConnectionStatusColorHelper.of(ConnectionStatus)` — colour resource id; `GradientTextHelper.doGradientTextForLogo(TextView)`, `doGradientTextForButton(TextView)`.
**Depends on:** contact/domain.
**Used by:** `ContactAdapter` (row colour), `StatusCircleHelper` (main screen circles), `MainActivity` (gradients).
**Invariants:** status colours follow `design/tokens.md`: HOT `hot_orange`, WARM `neon_pink`, CHILLY `brand_violet`, COLD `cold_blue`; no other class maps status to colour.
**Tests:** `frontend/helpers/ConnectionStatusColorHelperTest` (1): the map matches the token scale.
**Paints UI:** `ConnectionStatusColorHelper.of` — status colour for list rows and main screen circles; `GradientTextHelper.doGradientTextForLogo` (the scale in order, intentional) / `doGradientTextForButton` — text shaders (`brand_blue`, `cold_blue`, `inactive_gray`). See [ui-audit](../design/ui-audit.md).
**Problems:** NPE on null status; RADIAL/SWEEP modes untested; with zero view size the gradient is silently skipped and not recomputed on resize; a commented-out old method.
**Plans:** —
**Verified against code:** 2026-10-23, phase 2
