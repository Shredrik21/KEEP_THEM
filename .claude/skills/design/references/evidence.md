# Seeing the real screen

How design-* skills gather evidence. Code tells you what was meant; the screen tells you what happened. Use both.

## 1. Code recon (always)

- Stack: Views/XML (`res/layout`, `ViewBinding`, `Fragment`/`Activity`) or Compose (`@Composable`, `MaterialTheme`). Mixed projects are common; name which one each screen uses.
- Theme: `res/values/themes.xml` (parent `Theme.Material3.*`?), `styles.xml`, `colors.xml`, `dimens.xml`, `res/font`, `res/values-night`; or `ui/theme/{Color,Type,Theme,Shape}.kt`.
- The screen: layout file(s), the Fragment/Activity/ViewModel that binds it, adapters and custom views, code that paints at runtime (`setBackgroundColor`, `setTextColor`, `GradientDrawable`, `ValueAnimator`, `setVisibility`).
- Strings: `strings.xml`, `plurals`, locale folders (`values-ru`, `values-en`).
- Project design docs (see `project.md` / `CLAUDE.md`).

## 2. Device evidence via adb (when a phone or emulator is connected)

Check first, never assume:

```bash
adb devices                                   # a device must be listed as "device"
adb shell dumpsys window | grep -iE "mDreamingLockscreen|isKeyguardShowing|mShowingLockscreen"
```

If the device is locked or asleep, **ask the developer to unlock it**. Never type a PIN or pattern. If no device: continue from code and mark visual findings «не проверено визуально».

Useful commands:

```bash
adb exec-out screencap -p > <dir>/01-home.png          # screenshot (binary-safe)
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml <dir>/01-home.xml
adb shell am start -n <package>/<activity>              # open the app
adb shell input tap <x> <y>                             # tap (coordinates from the dump's bounds)
adb shell input swipe <x1> <y1> <x2> <y2> 300           # swipe / scroll
adb shell input keyevent KEYCODE_BACK
adb shell dumpsys activity top | grep -m1 ACTIVITY      # which screen is in front
```

Read the screenshot with the Read tool, so you look at it yourself. Save screenshots where the project keeps them (see `project.md`; otherwise a scratch directory) with numbered names: `01-home.png`, `02-contacts.png`.

The `uiautomator` dump gives, per node: `bounds`, `clickable`, `content-desc`, `text`, `resource-id`, `class`. Use it to:
- measure touch targets (bounds width/height in px ÷ density/160 = dp; density from `adb shell wm density`);
- find clickable nodes with empty `content-desc` and empty `text` (trigger 1);
- find text cut by bounds, overlapping nodes, nodes under the status bar (top < status bar height).

## 3. Stress conditions (they change device settings: ask first, always restore)

Changing these is visible to the developer on their phone. Say what you will change, get a yes, and restore in the same run, even if a step fails.

| Condition | Set | Restore |
|---|---|---|
| Largest font | `adb shell settings put system font_scale 2.0` (Android 14+; 1.3 on older) | `... font_scale 1.0` |
| Narrow screen (~320dp) | `adb shell wm size 720x1440` then `adb shell wm density 360` | `adb shell wm size reset` and `adb shell wm density reset` |
| Dark / light | `adb shell cmd uimode night yes` / `no` | previous value (`adb shell cmd uimode night` prints it) |
| Remove animations | `adb shell settings put global animator_duration_scale 0` | `... 1` |
| Slow motion (to judge easing) | `adb shell settings put global animator_duration_scale 5` | `... 1` |
| RTL | Developer options → Force RTL, or `adb shell settings put global debug.force_rtl 1` (and restart the app) | `... 0` |

Record the original values before changing them (`settings get ...`, `wm size`, `wm density`).

## 4. Accessibility spot checks

- TalkBack order and labels: from the dump, list clickable nodes top-to-bottom with their spoken name (`content-desc` or `text`). Unlabelled or duplicated names are findings.
- Grouping: a list row should read as one item ("Anna, writes in 2 days"), not five fragments (`android:screenReaderFocusable`, `importantForAccessibility`, Compose `Modifier.semantics(mergeDescendants = true)`).
- Headings: section titles marked `android:accessibilityHeading="true"` / `Modifier.semantics { heading() }`.
- Live updates: counters and snackbars that change without focus need `accessibilityLiveRegion` / `liveRegion`.

## 5. What to write down

For each screen inspected: the screenshot path, the dump path, the conditions (font scale, width, theme), and the build (`git rev-parse --short HEAD`, dirty or not). A report that does not say what was inspected cannot be approved.
