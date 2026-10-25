# frontend/helpers — shared UI utilities (status colour, text gradients)

**Packages:** `app/src/main/java/com/example/keepthem/frontend/helpers/`
**Purpose:** shared UI utilities.
**Files:** `ConnectionStatusColorHelper` (status → colour resource, the only such map in the app), `GradientTextHelper` (gradient on logo and button text), `StatusRingView` (avatar: initial on a dark disc in a ring filled by daysLeft / threshold in the status colour), `TemperatureScaleView` (HOT → COLD gradient line with a marker at the passed share of the limit), `ContactTexts` ("сегодня"/"вчера"/"N дн. назад", status text colour with CHILLY lightened to `brand_violet_text`, action hint by channel, encouraging line by status).
**Public API:** `ConnectionStatusColorHelper.of(ConnectionStatus)` — colour resource id; `GradientTextHelper.doGradientTextForLogo(TextView)`, `doGradientTextForButton(TextView)`.
**Depends on:** contact/domain.
**Used by:** `ContactAdapter`, `ContactsFragment`, `ContactDetailFragment`, `DetailRows`, `StatusCircleHelper` (main screen circles), `StatusBarView`, `MainActivity` (gradients).
**Invariants:** status colours follow `design/tokens.md`: HOT `hot_orange`, WARM `neon_pink`, CHILLY `brand_violet`, COLD `cold_blue`; no other class maps status to colour.
**Tests:** `frontend/helpers/ConnectionStatusColorHelperTest` (1): the map matches the token scale.
**Paints UI:** `ConnectionStatusColorHelper.of` — status colour for the list status stripe and main screen circles; `GradientTextHelper.doGradientTextForLogo` (the scale in order, intentional) / `doGradientTextForButton` — text shaders (`brand_blue`, `cold_blue`, `inactive_gray`). See [ui-audit](../design/ui-audit.md).
**Problems:** NPE on null status; RADIAL/SWEEP modes untested; with zero view size the gradient is silently skipped and not recomputed on resize.
**Plans:** —
**Verified against code:** 2026-10-25, iteration C (StatusCopy is the one language of a status; StatusRingView silence + halo + warmUp(); TemperatureScaleView removed; ContactTexts: daysAgo plurals, isSameDay, textColor; Feedback undo 6 s; TalkLogger passes the previous last interaction)
