# reminders — WorkManager jobs and notifications

<!-- No status here: it lives only in docs/MODULES.md. Language: English (ADR-12). -->
**Packages:** `app/src/main/java/com/example/keepthem/reminders/`
**Purpose:** a notification when contacts cool down, and a notification at a note's reminder date (ADR-18).
**Files:** `CoolingDetector` (pure rule: status crossed into CHILLY or COLD between the last check and now), `CoolingCheckWorker` (periodic: reads contacts from Room, compares with `ReminderSettings.lastCheck`, posts one grouped notification; the first run only stores the time), `NoteReminderWorker` (one-time, input: contact id, note id, title), `ReminderScheduler` (unique periodic work `cooling-check`, unique one-time work `note-<id>`, `delayUntil`), `ReminderNotifier` (channel `reminders`, notifications, deep link via `NavDeepLinkBuilder` to `contactDetail` or the pager), `ReminderSettings` (SharedPreferences `reminders`: enabled, period hours (default 12), last check).
**Public API:** `ReminderScheduler.schedulePeriodic(context, hours, replace)`, `cancelPeriodic`, `scheduleNote(context, note, now)`, `cancelNote`; `ReminderNotifier.createChannel`; `ReminderSettings.of(context)`; `CoolingDetector.cooledDown(contacts, lastCheck, now)`.
**Depends on:** contact/data, contact/domain, database, note/domain, screen-main (`MainActivity`, nav graph), contact-detail (`args`); androidx.work 2.10.0, navigation, core (NotificationCompat).
**Used by:** `KEEP_THEM_APP.onCreate` (channel + periodic work), `AppContainer.saveNoteUseCase()` (schedule/cancel on note writes), `SettingsFragment` (on/off, period).
**Invariants:** a contact is reported once per cooling step (HOT/WARM → CHILLY, CHILLY → COLD); nothing is posted without `POST_NOTIFICATIONS` (API 33+) or when reminders are off; note reminder in the past or 0 cancels the job.
**Tests:** `reminders/CoolingDetectorTest` (5), `ReminderSchedulerTest` (2). Workers are not covered (no work-testing yet).
**Paints UI:** notification texts: title "N контактов остывают" (plurals `reminder_cooled_title`), names separated by commas; note reminder "Напоминание из заметки" + note title; small icon `drawable/ic_heart` (monochrome vector).
**Problems:** the period is inexact (WorkManager, Doze); no work-testing tests.
**Plans:** work-testing tests for both workers.
**Verified against code:** 2026-10-25, iteration D (note works tagged by contact, cancelContactNotes on delete; NoteReminderWorker checks the note exists; noteReminderAt; CoolingCheckWorker keeps lastCheck while it cannot post; rescheduleAll; private notifications with a public version)
