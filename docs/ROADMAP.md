# Chronos roadmap

What the app does today, and what is worth building next. The public page
(`docs/index.html`) is the feature reference; this file is the plan.

Priority: **P1** = build next, **P2** = worth it, **P3** = nice to have.
Effort: **S** ≈ half a day, **M** ≈ 1–3 days, **L** ≈ a week or more.

## Shipped in 1.0.0

- [x] Exact alarms through `AlarmManager.setAlarmClock`, with an inexact fallback when the permission is refused
- [x] Full-screen ring screen over the lock screen, with snooze and dismiss
- [x] Repeat patterns (once / daily / weekdays / weekends / custom days)
- [x] Skip public holidays — built-in Indian national holidays plus user-added dates
- [x] Per-alarm sound, gradual volume, vibrate, snooze length and snooze limit
- [x] Alarms re-armed after boot, app update, clock change and timezone change
- [x] World clock from the device timezone database, searchable with a letter rail
- [x] Timer with snapping wheels, presets, foreground service, add-a-minute
- [x] Stopwatch with laps, fastest/slowest highlighting, persisted start instant
- [x] Settings: theme, accents, text size, 24-hour time, AMOLED black, alarm defaults, timer and stopwatch sounds, keep screen on
- [x] Backup / restore / factory reset
- [x] Diagnostics: log collection on by default, share, export .txt/.json/.md/.zip, clear
- [x] In-app update check and install from GitHub Releases

## Shipped in 2.0.0

- [x] Wake-up missions, up to five per alarm, run in order: Math, Typing, Color Tiles, Arrange Shapes, Find Numbers, Find Alphabets, Memory Tiles, Shake, Step
- [x] Missions that cannot run on a device (no step sensor, permission refused) step aside instead of trapping the user; a skip option appears after three minutes of ringing
- [x] Sleep and snoring recorder: microphone snore detection with per-event WAV clips, room-noise graph, movement index, seven-night strip and per-night report
- [x] Snore sensitivity (low / medium / high) and snore-clip saving toggle
- [x] Alarm wallpaper: up to eight images, random rotation per ring
- [x] Sound library: eight bundled tones in four categories, any device audio file, and recorded custom tones
- [x] Per-alarm mission, wallpaper and sound configuration

## Shipped in 2.1.0

- [x] Screen on/off tracking during a sleep session, registered at runtime inside the recorder
- [x] Total screen-off time as a sleep proxy, screen-on moments as wake-ups, unlock count
- [x] Sleep-onset marker (first screen-off) and a timeline bar of when the phone was in use
- [x] Live screen status while recording

## Shipped in 3.0.0 — visual and interaction upgrade

- [x] Motion system: shared durations/easings, haptics helper honouring the Haptic feedback setting, press-scale modifier
- [x] Custom spring toggle, sliding segmented control, circular progress ring, digit-ticker text, staggered list entry
- [x] Next-alarm hero card with a live countdown ring
- [x] Swipe-to-delete with undo snackbar, and a long-press menu (duplicate / turn off / delete)
- [x] Animated tab transitions and accent gradient background
- [x] Circular timer with a breathing ring and animated digits
- [x] Ring screen: pulsing clock, mission progress bar, cross-fading missions
- [x] World clock day/night tint and long-press reordering
- [x] Animated sleep graphs and level meter
- [x] Tabular figures so running clocks do not shift layout

## Shipped in 3.1.0

- [x] Live three-hand analog clock composable driven by the device time (hour, minute, second)
- [x] The app logo is that clock: shown in the top bar of every screen
- [x] Settings → Logo & clock: live preview, analog/digital style, second hand on/off, smooth sweep
- [x] Launcher icon redrawn as a three-hand clock face (10:10:30)

## Fixed in 3.1.1

- [x] Clock hands were sized as fractions of the radius, so at 38dp the second hand was under a pixel and the logo looked frozen — all strokes now have pixel minimums
- [x] Small sizes use a simplified face: no minute ticks, thicker hour/minute hands, longer accent second hand
- [x] Clock state refreshes five times a second (33ms with smooth sweep), so movement is visible
- [x] Tap the logo to open a full-screen clock with the ticking digital time

## Shipped in 4.0.0 — home-screen widgets

- [x] Clock widget: live analog clock (1×1 and larger), self-updating
- [x] Next alarm widget with a live countdown
- [x] Alarm list widget with up to three alarms and working on/off toggles
- [x] Timer widget with self-counting Chronometer, Start / Pause / Reset, and persisted state
- [x] Stopwatch widget with Start / Pause / Reset
- [x] Holidays widget with the next three holidays
- [x] Timer presets widget: one tap starts a saved preset
- [x] Once-a-minute refresh alarm for the text widgets; cancelled when no widgets are placed
- [x] Wi-Fi-only update option (uses the network-state permission)
- [x] USE_FULL_SCREEN_INTENT added for the alarm takeover on Android 14+

## Fixed in 4.1.0

- [x] **Bug:** the hour/minute/second wheels only changed the display — the timer that actually ran kept its old duration, so anything other than the last-set value "did not work". The engine is now the single source of truth and the wheels write straight into it.
- [x] **Bug:** Reset returned to the stale duration instead of what the wheels showed; it now returns to the configured duration and the wheels stay in step.
- [x] Added a − button next to +, with a configurable step (1/2/5/10/15 minutes) in Settings → Timer
- [x] Timer notification now ticks by itself and carries Pause, +N min, Stop and New timer actions
- [x] Optional floating timer bubble (draggable, tap to open, long-press to hide) with a permission shortcut in Settings

## Shipped in 4.2.0

- [x] Digital clock widget with seconds and date, drawn by TextClock so it ticks itself
- [x] One-tap widget pinning from Settings (requestPinAppWidget) with a clear fallback message
- [x] Widget guide dialog lists all eight widgets

## Shipped in 5.0.0 — widget styling

- [x] Analog widget redrawn by Chronos itself (ClockFaceRenderer) instead of the platform AnalogClock: brand rim, minute ticks, coloured hands
- [x] Digital widget: four time formats as separate layouts (12h / 12h+sec / 24h / 24h+sec)
- [x] Background styles: none, half-transparent, white, blue, custom colour
- [x] Text colour palette (8), automatic dark ink on a white background, text size 12–48sp
- [x] Live preview in Settings → Widget style, applied to widgets immediately

## Fixed in 5.1.0 — audit pass

- [x] Defensive hardening of every risky call in Settings (overlay check, widget refresh, slider value, time formatter)
- [x] Diagnostics moved to the ⋮ menu so it works even when Settings does not
- [x] Crash banner on next launch with a one-tap "Send log"
- [x] OEM overlay-permission check guarded, widget refresh guarded, slider clamped, formatter cached
- [x] Widget face bitmap reduced from 512px to 320px
- [x] Backup now includes timer presets and sleep sessions
- [x] `docs/AUDIT.md` records what was fixed and what is still missing

## Fixed in 5.1.1

- [x] **Root cause of the Settings crash:** a date pattern was formatted from a `LocalTime`, which has no day-of-week field. Now formatted from `LocalDate`, and guarded.
- [x] Same latent bug fixed in the full-screen clock dialog (opened by tapping the logo)

## Fixed in 5.2.0 — audit round

- [x] Timer-finished notification moved to a loud IMPORTANCE_HIGH channel (it was silent)
- [x] Step mission now requests ACTIVITY_RECOGNITION when it appears
- [x] FileJanitor removes orphaned wallpapers and snore clips on launch
- [x] Alarm ids are timestamp-based and never reused
- [x] Back on the ring screen snoozes instead of leaving it ringing
- [x] Non-null assertions removed, widget refresh guarded

## Changed in 6.0.0

- [x] **Removed** the entire sleep tracker: SleepService, SleepStore, the Sleep tab, snore clips, sleep settings, sleep backup entries and the microphone foreground service
- [x] **Added bedtime mode:** scheduled bedtime and wake-up alarms, reminder notification, optional Do Not Disturb with permission shortcut, and a dark nightstand screen with the next alarm and a dim toggle
- [x] Bedtime re-armed on boot, clock change and timezone change

## Shipped in 6.1.0 — wellness

- [x] New **Wellness** tab with five sections: Today, Workout, Breathe, Progress, Learn
- [x] Today: steps against a goal ring, water in 250/500 ml taps, sleep in 30-minute steps, five tickable habits, one-tap workout and breathe
- [x] Step count from the device step counter, with a per-day baseline so a reboot moves the baseline instead of the number, and ±500 manual correction when there is no sensor
- [x] Workout: four routines with sets, reps and form cues; a session is persisted the moment it starts; log a set in one tap or add a custom exercise with sets, reps and weight; duration and volume are computed from what was logged
- [x] Breathe: four patterns (calm 4–6, box, 4–7–8, physiological sigh) driving the circle and the cue, 3–20 minute sessions, bell from the bundled tones
- [x] Progress: seven-day totals, day-by-day step chart, and a streak that counts only days with something logged
- [x] Learn: eight pose references drawn in the app, plus follow-along suggestions that open a search on the service named beside them
- [x] Optional Health Connect sync for steps, water and sleep; a sync only raises a value and never overwrites a manual entry
- [x] Wellness goals and bell settings, wellness records in the backup file and in factory reset
- [x] Unit tests for the step baseline, week totals, streak rule and JSON round-trip

## Shipped in 6.2.0 — deeper health data

- [x] Heart-rate card on Today: reads the phone's own sensor while the card is on screen, shows bpm, band and the time of the last reading, and stops after 30 seconds
- [x] `BODY_SENSORS` requested at the moment the user taps Allow, never at launch; the background body-sensor permission is deliberately not requested
- [x] Background sync: a WorkManager job every six hours folds today's steps, water and sleep in while the app is closed, needs the Health Connect background read permission, skips itself when the permission is missing, and is cancelled when the sync setting is turned off
- [x] History import: one tap pulls the last 84 days, which needs the Health Connect history permission (past the default 30-day window)
- [x] A sync only raises a value; a hand-typed number is never lowered
- [x] Unit tests for the merge rule, the heart-rate bands and the JSON round-trip with heart rate

## Fixed in 6.2.1 — in-app update

- [x] **Bug:** a failed update check was reported as "You're on the latest version", because every exception was turned into `null`. The check now returns a result, names the cause (no connection, timeout, GitHub rate limit, HTTP error, release without an APK) and logs it
- [x] **Bug:** the updater never checked whether Android allows Chronos to install packages, so on a device where that switch was off the installer opened and nothing happened. Settings → About now shows "Allow app installs" and opens the right system screen
- [x] **Bug:** a proxy or Wi-Fi login page served as `200` was written to disk as an `.apk` and handed to the installer. The download is now checked for the zip header and for the size GitHub reports
- [x] Redirects are followed by hand, so a refused hop is reported instead of silently producing a truncated file
- [x] Unit tests for the version comparison and the APK check

## Shipped in 6.3.0 — tasks, calendar and special access

- [x] Life hub: one bottom-bar entry holding Tasks and Wellness, so the bar stays at five items
- [x] Four task levels that read the same list: Today → Week (Monday–Sunday) → Month (whole weeks) → Year (twelve months), each with done/total progress
- [x] Projects: tasks grouped by project with their own progress; deleting a project unlinks rather than deletes its tasks
- [x] Task details: notes, date picker, all-day or 09:00/12:00/18:00, priority, project and repeat (daily/weekly/monthly); completing a repeating task creates the next occurrence
- [x] Reminders through the same exact-alarm path as the clock, with an inexact fallback when the permission is refused
- [x] Calendar view: month grid with tasks and phone-calendar events, day detail, and "add to phone calendar" on a task
- [x] Calendar read/write permissions, requested in context and reported when refused
- [x] Special access screen: every switch from Android's special-access list with its real state and a deep link
- [x] Tasks and projects in the backup file and in factory reset
- [x] Unit tests for the week/month/year maths, rollups, repeats and the JSON round-trip

## Fixed in 6.3.1 — update progress

- [x] **Bug:** the update row said "Downloading update…" with no progress at all, because the download ran as a single blocking copy. It now reads the file in chunks and reports bytes written, and the row shows a real progress bar with a percentage and "x of y MB"
- [x] Progress is throttled to about a hundred updates per download (1% or 256 KB), so a 14 MB APK drives a smooth bar without a state write per chunk
- [x] A late progress update can no longer overwrite the finished or failed state
- [x] Unit tests for the copy loop: monotonic, ends at the full size, throttled, and still reports when the total size is unknown

## Fixed in 6.4.0 — Health Connect connect flow

- [x] **Bug:** connecting asked for the optional background and history permissions in the same request as the record reads. A Health Connect build that does not know those strings rejects the whole request, so the button appeared to do nothing. The full set is tried first and the request is retried with the required set alone
- [x] **Bug:** the manifest was missing the `androidx.health.ACTION_HEALTH_CONNECT_SETTINGS` intent query, which Health Connect needs on Android 14+ to be visible at all
- [x] Health Connect now asks for **read and write** together: `WRITE_HYDRATION` and `WRITE_EXERCISE`
- [x] A glass of water logged in Chronos is written back as a hydration record; a finished workout is written as an exercise session
- [x] "Connected" now means read and write are both granted, and the card says which one is missing
- [x] **Bug:** the Special access rows kept showing the old state after the user changed a switch in system settings — the refresh counter was never read, so nothing recomposed. Rows now refresh when the app returns to the foreground

## Shipped in 6.5.0 — checklists in tasks

- [x] A task can carry a checklist: add a step, tick it (struck through), remove it
- [x] The task row shows "2/4 steps" when a checklist exists; tapping the task opens it
- [x] Steps can be added while creating a task, or later from the task itself
- [x] Checklists are stored with the task, so they survive backup, restore and factory reset
- [x] Older records with no checklist still load unchanged
- [x] Unit tests for ticking, adding, removing, the progress count and the JSON round-trip

## Fixed in 6.5.1 — Health Connect crash

- [x] **Bug:** opening the Wellness tab or tapping Connect could crash the app. Every Health Connect entry point now fails soft: the status check, the client creation, the permission read, the reads and both writes are all wrapped, and a failure becomes a message on the card plus a line in Diagnostics
- [x] Permission names are built lazily and guarded — a client older than the one the app was compiled against used to throw while the object initialised, which took the whole app down on first use
- [x] An empty permission set can no longer count as "connected"
- [x] Connect says "This Health Connect build is too old for Chronos — update Health Connect" instead of failing silently when the permission names cannot be resolved

## Fixed in 6.5.2 — About & updates shortcut

- [x] **Bug:** "About & updates" in the ⋮ menu opened Settings at the very top, so the update row was several screens down. It now opens Settings already scrolled to the About card; the plain "Settings" entry still opens at the top

## Shipped in 6.6.0 — realtime steps

- [x] **Bug:** today's steps only counted from the moment the app was opened, because the first reading of the day became the baseline and everything walked before that was invisible
- [x] The baseline is now resolved properly: a stored baseline is used; a phone that rebooted after midnight counts every step since boot; otherwise the card says plainly that the count started when Chronos was opened
- [x] The listener runs at the sensor's UI rate while the card is on screen, and the value is flushed when the card closes so no steps are lost
- [x] A six-hourly worker records the day's baseline even when the app is never opened, so the next day starts at zero
- [x] With Health Connect connected, today's totals are re-read every ten seconds while the card is open — realtime, not on a button press
- [x] Unit tests for the baseline resolution (stored / rebooted / started now) and the step delta

## Shipped in 6.7.0 — universal logging

- [x] Rolling log: three files of 2 MB each, ISO-8601 timestamps with milliseconds and the device offset, a session id per launch, thread-safe writes
- [x] Masking on the way in: passwords, tokens, authorization headers, GitHub tokens, JWTs, long hex keys, emails, Indian phone numbers and card-like numbers become `[redacted]` before anything is written
- [x] Crashes write the full stack trace, not just the exception's message
- [x] Platform buffer: `logcat -d` for this app's own process, with a switch and a "Capture now" action
- [x] Activity lifecycle: created / started / resumed / paused / stopped / destroyed, including whether an activity was recreated
- [x] Breadcrumbs: tab switches and the actions that matter, in order
- [x] Network: every request with URL, status, bytes and duration
- [x] Device snapshot at launch and at export: Android version, model, ABI, battery, charging, memory, low-memory, network, storage
- [x] Exports (.txt / .md / .json / .zip) carry the device and session header
- [x] Unit tests for the masking rules

## Fixed in 6.7.1 — what the first real log showed

- [x] **Bug:** 96 update-check failures in 67 seconds filled a third of the log. The check is now throttled to one per two seconds, and a repeated identical failure is written once and then counted instead of repeated
- [x] **Bug:** masking redacted epoch timestamps, so `Alarm 1 scheduled for 1794303000000` lost its only useful value. Card numbers are now masked only when they pass the Luhn check
- [x] Alarm lines carry the ISO time next to the epoch
- [x] Step readings are logged (first reading, then every 250 steps) — the log had no step values at all, so a "steps are wrong" report could not be checked
- [x] The Health Connect card logs its status when shown, so "cannot connect" is visible without a tap

## Shipped in 6.8.0 — screen time

- [x] Screen time area in the Life hub: total time, unlocks, screen-on count and apps used, from Android's own usage database
- [x] Most-used apps with their share of the day, plus a full per-app list with time and open counts
- [x] Notifications per app per day, from a notification listener that stores **only counts** — never a title, text or sender — for 14 days
- [x] Daily limits (15–120 min) per app, enforced by a foreground watcher that polls the foreground app and shows a full-screen blocker with "Go home" / "5 more minutes"
- [x] Usage access and Notification access are now used for real, and the Special access screen says so
- [x] Without the grants the tab explains what is missing and opens the right system screen — no fake zeros
- [x] Unit tests for the duration formatting, limit maths, ordering and share-of-day

## Shipped in 6.8.1 — screen time widget

- [x] 2×1 home-screen widget: today's screen time, the most-used app with its time, and unlock / screen-on / alert counts
- [x] Usage is re-read at most every five minutes; the once-a-minute tick rebuilds the views from the cached numbers instead of querying a day of usage events
- [x] Follows the widget background, text colour and accent chosen in Settings, and taps through to the app
- [x] Without Usage access it says so and opens the app rather than showing zeros
- [x] Listed in the widget guide, with a one-tap "Screen time" pin button

## Fixed in 6.8.2 — widget names

- [x] **Bug:** every widget showed the same name in the picker, because all nine receivers carried `android:label="@string/app_name"`. Each one now has its own label — *Chronos · Analog clock*, *Chronos · Digital clock*, *Chronos · Next alarm*, *Chronos · Alarm list*, *Chronos · Timer*, *Chronos · Stopwatch*, *Chronos · Holidays*, *Chronos · Timer presets*, *Chronos · Screen time* — and its own one-line description in the widget info file

## Fixed in 6.8.3 — what the second log showed

- [x] **Steps sat at zero until the user walked.** A step counter sends no events while the phone is still, so the card only filled in after the first step. Opening the card now does one 2-second sensor read and shows today's count immediately (logged as `opened: cumulative=… baseline=… today=…`)
- [x] **The Health Connect connect flow left no trace.** The log showed `card shown: status=Ready` and nothing else, so "cannot connect" could not be answered. The tap, the requested permission count, the system's result, and what is still missing are all logged now
- [x] The card also logs the granted / background / history state after it is read

## Shipped in 6.9.0 — the permission controller workaround, real steps, always-on

- [x] **Health Connect on this phone cannot open its permission screen** — the system component "Permission controller" crashes, which took Chronos with it. The card now catches that, says so plainly, and offers **Open Health Connect** so the permissions can be granted by hand in Health Connect → App permissions → Chronos
- [x] Every step of the connect attempt is logged: the tap, how many permissions were asked for, what the system returned, what is still missing
- [x] **Step sensor fallback:** phones without `TYPE_STEP_COUNTER` now use `TYPE_STEP_DETECTOR` and add up the events; the card also names which sensor it is using, and logs it
- [x] Steps show immediately on opening the card (one read, then the live listener), and the log says which path produced the number
- [x] **Background service:** Settings → Keep running in background starts a low-priority foreground service so steps, health sync and limits keep working when the app is closed; it writes a heartbeat (uptime, steps, Health Connect state, limits, battery, network, memory) every fifteen minutes
- [x] The battery-optimisation row now requests the exemption for Chronos directly
- [x] The service is restarted on boot when the setting is on

## Cleaned up in 6.9.1 — stdlib instead of hand-rolled code

- [x] Four copies of "today as an ISO date" (wellness, tasks, screen time, the wellness store) and two copies of the "1 h 20 m" formatter became one `common/Dates` helper
- [x] `formatSteps` hand-rolled digit grouping → `String.format("%,d")`
- [x] `Alarm.dayShort`'s nine-line `when` → `DayOfWeek.getDisplayName(SHORT, ENGLISH)`
- [x] `Alarm.timeText` manual 12/24 hour maths → `LocalTime` + `DateTimeFormatter`
- [x] The task grid's `listOf("M","T","W","T","F","S","S")` → `DayOfWeek` narrow names
- [x] `LogExporter`'s `SimpleDateFormat`/`Date` → `java.time`, matching the rest of the app
- [x] `StepCounter.readCumulativeOnce` polled the sensor every 50 ms → `suspendCancellableCoroutine`, one registration and one resume
- [x] Unit tests for the shared date helper

## Shipped in 6.9.2 — permission audit and a Health Connect that explains itself

- [x] Permission audit against every feature: the manifest was already complete for alarms, timers, calendar, sensors, usage, overlay and the two services; the one real gap was **`QUERY_ALL_PACKAGES`**, without which Screen time could only show `com.whatsapp` instead of WhatsApp
- [x] **Connect asks for fewer permissions first** — only the required read+write set. The optional background/history pair moved to its own "Background access" button, so a fragile system screen has less to fall over
- [x] The card now checks whether the Health Connect permission screen can even be resolved on this phone. When it cannot, it says so and offers **Update Health Connect** (Play listing) and **Open Health Connect** instead of looking dead
- [x] Every one of those paths is logged

## Shipped in 6.10.0 — steps that keep counting

- [x] **Bug:** steps were only counted while the Today card was on screen, because that card owned the sensor. The sensor now has one owner, `StepTracker`, shared by the card and the background service — so walking with the app closed counts, and two listeners can never double-count a detector event
- [x] With **Keep running in background** on, the service holds the sensor and the card only observes it; with it off, the card starts and stops the tracker as before
- [x] The six-hourly worker also snapshots the counter, for phones where the service is off
- [x] Every path logs: `card opened: sensor=… permission=… trackerRunning=…`, `listening on counter (shared tracker)`, `worker snapshot …`, `stopped (shared tracker)`
- [x] 32 new unit tests from a parallel agent: alarm scheduling (`nextTriggerMillis`, repeat days, holiday skip, the 401-day null case), `timeText`/`meridiem`/`repeatSummary`/`dayShort`, and damaged-record handling in both JSON codecs

## Shipped in 6.10.1 — accessibility, docs and a smaller log

- [x] Accessibility from a parallel agent: the custom switch announces its role and on/off state, segmented controls announce selection, the alarm card is reachable by TalkBack at all (it was `pointerInput` only), colour-only swatches and mission tiles have descriptions, and several icon descriptions were made specific
- [x] Docs from a parallel agent: every stale claim corrected against the code (removed sleep tracking, nine widgets with their real names, three Life areas, the screen-time widget, what the background worker really does), plus a "Known device issues" section for the Health Connect permission-controller crash
- [x] Two comments that lied about the code (the Life hub's "two halves", the widget doc crediting `AnalogClock`) corrected

## Shipped in 6.11.0 — activity from other apps

- [x] New **Activity** section in Wellness: reads the exercise sessions, distance and active energy that other apps already recorded (Google Fit, Samsung Health, a watch, a bike computer) through Health Connect — Chronos does not run a second tracker
- [x] Three new read permissions: `READ_EXERCISE`, `READ_DISTANCE`, `READ_TOTAL_CALORIES_BURNED`
- [x] Sessions are de-duplicated by start time and type, so a repeated sync cannot double a ride; they are stored with the rest of wellness data and travel in the backup file
- [x] The readable type name comes from the client's own constants (walking, running, treadmill, cycling, stationary bike, hiking, strength, swimming, yoga), with the record's title as the fallback
- [x] Today's distance and energy are shown as tiles; without Health Connect the section says what it needs instead of showing zeros
- [x] The six-hourly worker pulls activities too, so the list fills without opening the screen

## Shipped in 6.11.0 — Digital-Wellbeing depth and a calmer Wellness UI

- [x] Screen time now reads like Digital Wellbeing: an hour-by-hour chart for today with the current hour picked out, a seven-day trend with the average day and the busiest day, first and last pickup, the longest single app session with its app name, and the count of sessions over five minutes
- [x] All of that maths lives in `ScreenTimeLogic` with 12 new tests: buckets split at the hour, segments clipped at midnight and at the day boundary, bar scaling with a flat all-zero day, the average ignoring empty days, the busiest day with ties, and the longest session
- [x] One pass over the usage event stream now answers five questions instead of one, so the extra figures do not cost extra scans
- [x] Wellness got a visual layer: a gradient hero for today's steps with the count inside the ring, a Canvas bar chart for the seven-day progress, stat tiles for the week totals, and a small spacing scale
- [x] Without usage access the screen still shows the explanation card and never a chart of zeros

## Fixed in 6.11.1 — the crash the log caught

- [x] **Crash:** setting a daily limit closed the app. The Limits tab keeps two lists in one scroll view — DAILY LIMITS and SET A LIMIT — and both used the package name as the item key, so the moment an app had a limit it appeared twice and Compose threw `Key "com.instagram.android" was already used`. Keys are now prefixed per section, and an app that already has a limit no longer appears in the set-a-limit list
- [x] Same class of bug closed elsewhere: the task list's overdue and today sections, and the day view, key by section now too
- [x] **Health Connect on this phone has neither a permission screen nor a settings app** — the log shows `No Activity found to handle Intent act=android.health.connect.action.HEALTH_HOME_SETTINGS`. The card no longer offers a button that cannot work: it says Health Connect has to be installed or updated from Play, and only shows "Open Health Connect" when that screen actually exists
- [x] Alarm rescheduling now logs how many alarms it armed instead of the same sentence on every call

## Fixed in 6.12.0 — limits that actually block

- [x] **Why a 15-minute limit never fired:** the watcher reset the day's counter to whatever the phone's usage bucket reported, once a minute. When that bucket came back lower (or empty), the time already counted was wiped, so the number could never reach the limit. The counter now only ever moves forward
- [x] Time between refreshes is added per tick, and only while the screen is on, so a locked phone no longer accrues time
- [x] **Setting a limit now switches the watcher on.** A limit with the watcher off was the other half of the bug: nothing enforced it
- [x] The Limits tab opens with a readiness card: usage access, draw-over-other-apps, watcher — each with a Fix button, because without all three a limit cannot be enforced
- [x] The service logs its state once a minute (`fg=… used=…s limit=…m screenOn=… usageAccess=… overlay=… blocking=…`) and says at start which of the two permissions is missing

## Shipped in 6.13.0 — vitals, and a Wellness area you can scan

- [x] **Sleep** section: last night as hours and minutes, a sleep score ring, asleep and awake minutes, a seven-night chart, presets to log a night by hand. Health Connect 1.1 carries only asleep/awake, so the screen shows those two and says stage detail needs a watch that writes stages
- [x] **Body** section: weight with a manual stepper, height, BMI with its band and a note that it is a guide, resting heart rate and blood oxygen tiles, and a weight trend once two days have a number
- [x] New Health Connect reads: resting heart rate, oxygen saturation, weight, and the night's stages — each skipped when it was never recorded, so a phone without a band simply shows an em dash
- [x] `DayLog` carries the vitals; they survive the backup file and a damaged record is skipped, not thrown
- [x] `WellnessLogic.bmi`, `bmiLabel` and `sleepScore` are pure and covered by six new tests; the score falls back to duration alone when the source has no stage detail, instead of punishing the night for data the phone never had
- [x] Wellness bar simplified: Today, Sleep, Activity, Body, Mind, Progress — Today becomes a dashboard of four tiles and one quick-add row

## Shipped in 6.14.0 — a design system, not a colour picker

- [x] **Eight named looks** instead of loose accent colours: Chronos Midnight, Obsidian (AMOLED), Aurora, Ocean, Forest, Sunset, Lavender, Minimal. A look fixes its accent *and* its surface tints together, so a choice cannot produce an unreadable app
- [x] Semantic tokens added: `StatusColors` (success, warning, info with their foregrounds), `Radii` (8/12/16/24 dp) and a `ChronosType` scale with **tabular numerals** for anything numeric
- [x] Light / Dark / Follow system / AMOLED all still work, and the old accent picker stays as the "custom" path
- [x] Settings has a Look picker showing each preset's name, character and accent dot, with the selection announced to a screen reader

## Shipped in 6.16.0 — motion, and a gate that keeps the tokens honest

- [x] **Reduce motion** setting: transitions keep their shape and take no time. Android's own "remove animations" developer switch is not readable from an app, so the app offers its own and [Motion.duration] honours it
- [x] **Design token gate** in CI (`scripts/design-tokens.sh`): counts hard-coded colours, font sizes and corner radii per screen file and compares them with `docs/design-baseline.txt`. A file that gains one fails the pull request; a file that loses them must lower its baseline, so the number can only go down. Baseline today: 21 files, worst are Missions (42) and Settings (24)
- [x] Life/Wellness and Screen time restyled onto the tokens, and the nine widgets brought onto one radius, one padding scale and one accent source (parallel agents)

## Shipped in 6.17.0 — Life, Screen time and the widgets onto the tokens

- [x] Life hub and Wellness: one bar control for both switchers, a dominant action per section, an empty state per section, Activity gets a loading state while Health Connect is read, and every honesty note kept word for word
- [x] Screen time: hero with the goal progress, charts on the tokens with the current hour marked by a wash **and the word "now"**, limit states said in words (Over / Close), and loading / error / empty states per tab
- [x] The nine widgets: one padding scale and one radius, an accent that finally follows the chosen look instead of a private six-colour map, contrast measured per background (the light background was unreadable before — 1.05:1), state in words (Over / On / Off), and every string moved into strings.xml
- [x] Widget drawables: corner radii now come from the dimens tokens, and the see-through background gained a faint scrim so light ink cannot vanish on a light wallpaper
- [x] Design baseline regenerated from the restyled screens — the gate now measures the lower number

## Shipped in 6.18.0 — the rest of the token queue

- [x] Settings: 18 font sizes and 3 radii became tokens; the widget preview's colours are named once, with a comment saying they are the widget's real colours and not theme colours
- [x] Two tokens added because the scale had no step for them: `ChronosType.micro` (11sp) and `Radii.xs` (3dp)
- [x] Missions, the shared task views, Workout/Learn/Meditate and the five smaller screens restyled onto the same tokens (parallel agents)

## Shipped in 6.19.0 — the token queue is empty

- [x] Missions and the mission picker: 56 hard-coded values down to 3. The 3 that remain are the puzzle palette — the odd-one-out grid has to draw colours that differ, or there is no puzzle — defined once with that comment. Every tile also carries a numeral and a description, so a screen-reader user can name them
- [x] Mission states in words: a wrong answer and a right answer each say what happened; the picker says "Nothing to solve yet" / "Five missions is the maximum" / "Ready. 3 missions will run in order"
- [x] Shared task views, Workout, Learn and Meditate, and the five smaller screens (sound picker, diagnostics, wallpaper, special access, explore) onto the tokens — every one of them to zero
- [x] Workout now reports whether the session reached Health Connect, with the failure written out rather than swallowed
- [x] Diagnostics got a labelled loading state while logcat is collected, and an empty state when there is nothing to export
- [x] **Design baseline: 24 files → 3.** What is left is the puzzle palette, the widget preview's real colours, and three derived numeric steps in Screen time

## Shipped in 6.20.0 — Sadhana: Trataka and the other practices

- [x] **Trataka**: a steady point to look at, a stopwatch that restarts at every blink, and a saved record of your **longest unbroken hold**. The screen stays awake while you practise and tells you plainly that the blink count is yours — Chronos cannot see your eyes, and a camera watching them would be a worse trade than a button
- [x] **Japa**: a 108-bead round with a bell at every completed round; the result is kept in rounds, not taps
- [x] **Dhyana, Mauna, Yoga Nidra, Chakra and Om**: one timed sit, opened and closed by the bell, counting up rather than down — sitting longer than the bell is not a failure
- [x] New **Sadhana** area in Wellness: every practice with the best result you have for it and how many sessions you have done
- [x] Sessions are stored with the rest of wellness data, survive a damaged record, and travel in the backup file
- [x] Seven unit tests for the model: how a hold reads, a hold with no blink, japa rounds, a timed sit, and an unknown practice

## Shipped in 6.21.0 — limits that are actually limits

- [x] **The day starts at 7 am**, not midnight. A limit that resets at 00:00 hands a fresh allowance to anyone still awake after it. Settings → Screen time → "Day starts at" (5–9 am), and every counter, limit and total now uses that one boundary
- [x] **The blocker offers the three ways out that were asked for**: 10 more minutes (recorded against the day), off for today (comes back at the next day boundary), or raise the limit
- [x] **The blocked app's background work is stopped** with `killBackgroundProcesses` — an app that keeps syncing and notifying has not really been stopped
- [x] A limit is now the stored limit **plus today's bonus**, and "off for today" wins over it, so the numbers on screen and the numbers the watcher enforces are the same ones
- [x] Accessibility-based blocking (so a limited app cannot be opened at all) and a health panel that says exactly which check is failing, in parallel
- [x] Five tests for the day boundary: 1 am belongs to yesterday, the day ends 24 hours after it starts, and a midnight start still behaves like the old calendar day

## Shipped in 6.22.0 — guided yoga and meditation, step by step

- [x] **A guided player**: one step at a time, timed, with the instruction and a short cue kept on screen, the bell at every change of step, and a thin progress bar for the whole session. Previous / Next / End, and the screen stays awake
- [x] **Twelve complete practices**: six yoga (Surya Namaskar with a breath on each of its twelve steps, morning warm-up, standing flow, seated folds, bedtime stretch, savasana) and six meditations (settling in, body scan, mindfulness of breathing, loving-kindness, Yoga Nidra, walking meditation)
- [x] Every step carries the alignment that keeps it safe, and every session carries its own caution — no headstand, no shoulder stand, no breath retention, and a plain line about pain, pregnancy and injury
- [x] Finished sessions are recorded and travel in the backup file
- [x] Tests that hold the content honest: no empty step, no zero-length step, no session without a note, unique ids, both kinds present

## Changed in 6.23.0 — the time-limit feature is switched off

- [x] **The whole limit feature is off**: no Limits tab, no watcher, no blocker, no accessibility guard, no limit settings, no limit rows in Special access
- [x] Screen time itself is untouched — today's total, the hourly chart, the seven-day trend, per-app usage, launches, notification counts and the screen-time widget all still work
- [x] The code is **kept, not deleted**, behind `Settings.limitsEnabled` (default off). Every entry point checks it, so nothing of the feature can run while it is off, and it can be switched back on without being rebuilt
- [x] A running watcher stops itself on its next tick when the flag is off, rather than waiting for a reboot

## Fixed in 6.24.0 — the control audit

- [x] **Alarm reliability:** the ringing service now holds a partial wake lock, so a phone that has been asleep for hours rings on time instead of minutes late
- [x] **Android 14 full-screen alarm:** the app checks `canUseFullScreenIntent()`, logs it in words, and shows a Fix row in Special access — before, a refused full-screen alarm looked exactly like a broken alarm
- [x] **Timer in deep sleep:** the end of a timer is an exact AlarmManager alarm now, not a coroutine `delay` that stops when the CPU sleeps; cancelled on pause, stop and reset
- [x] **Widgets on time:** the minute tick is exact (with a wake-up fallback) and arms the next one, instead of `setRepeating` drifting in Doze
- [x] **Reboot:** the widget tick and the task reminders are re-armed along with the alarms and the bedtime window
- [x] **Bedtime DND** restores the filter the phone had before, instead of forcing "all" and undoing the user's own choice
- [x] `docs/AUDIT.md` records every finding, fixed and open, with the file it lives in

## Changed in 6.25.0 — Quick add and Appearance hidden

- [x] **Quick add** (Wellness → Today) is not drawn. The water tile no longer scrolls to a row that is not there, and the empty state stops telling people to use it. Water, steps and sleep are still logged from their own sections
- [x] **Appearance** (Settings) is not drawn, and its chip is gone from the section index. The theme, look, accent, 24-hour time, AMOLED, reduce motion and world-clock seconds all keep working — only the screen to change them is hidden
- [x] Both are flags (`quickAddEnabled`, `appearanceEnabled`, default off) rather than deletions, so either can come back without being rebuilt

## Changed in 6.26.0 — Health Connect gone, the phone tracks instead

- [x] **No Health Connect connect option**: the card, its Connect button, its permission prompts, the background sync job and the activity Sync button are all hidden behind `Settings.healthConnectEnabled` (default off). Nothing of it runs, so it cannot ask for permissions either
- [x] **The phone tracks on its own**: steps from the step sensor (already real), plus **distance and active energy derived from those steps** — with the method stated on screen and both labelled "estimated", because no phone measures them
- [x] Stride is 0.415 of height when a height is known, 0.762 m otherwise; energy is 0.04 kcal per step at 70 kg, scaled by weight. A run reads short and the label says so
- [x] The copy that pointed at Health Connect now says what actually happens: steps counted by this phone, water/sleep/weight entered by hand, nothing leaves the device
- [x] Six tests pin the method: no steps means no estimate, stride from height, energy scaling, and the two formats

## Shipped in 6.27.0 — interval reminder

- [x] **Every X minutes inside a daily window**: a notification every 15/30/45/60/90 minutes (or ±5 steps) between a start and an end hour, with your own label
- [x] **It chains itself**: when one fires it arms the next with `setExactAndAllowWhileIdle`, so it keeps exact timing in Doze — and falls back to a wake-up alarm when exact alarms are not allowed
- [x] **Survives a restart**: the config is stored and the boot receiver re-arms it along with the alarms and widgets
- [x] **The screen says when the next one is due**, and if exact alarms are blocked it says so and offers the system screen to allow them
- [x] A test reminder button, and a note that the reminder comes back after a restart
- [x] Nine unit tests for the rule: before the window, inside it, past the end, exactly on the end, after the window, an overnight window, off, invalid, and the clock formatting

## Shipped in 6.28.0 — custom task time, custom repeat, About jump

- [x] **Task time is no longer four presets**: the pills stay for the common cases, and **Pick any time…** opens an hour-and-minute wheel for 06:45, 23:15, anything
- [x] **Custom repeat**: Never / Daily / Weekly / Monthly / **Custom** — and Custom lets you say **every N minutes, hours, days, weeks or months** (every hour, every 3 days, every 2 weeks). The row reads it back as a sentence: "every 2 hours"
- [x] **About & updates lands on the About card**: the list now has a tail the height of most of a screen, so the last sections can scroll to the top instead of stopping where the content runs out; and the jump waits for the section index instead of guessing three frames
- [x] **Audit fixes**: a disabled alarm now has no next trigger (the caller cannot forget to check), an out-of-range hour or minute is clamped rather than throwing inside the scheduler, `meridiem()` follows the same clamp as `timeText()`, and only real weekdays survive a load (a stored 0 or 9 used to make an alarm never fire)
- [x] Eleven new tests: custom repeat in every unit, the sentence form, and the four alarm clamps

## Shipped in 6.29.0 — choose your features

- [x] **Settings → Features** (new, first section): one switch per feature — World clock, Stopwatch, Tasks, Wellness, Screen time, Interval reminder, Bedtime mode. Alarms and the timer are always on; everything else starts **off**, so a fresh install is a clock
- [x] **The bottom bar follows the switches**: World, Stopwatch and Life appear only when their feature is on; the index is clamped so turning one off never leaves you on a missing tab
- [x] **Life hub areas** filter too: Tasks, Wellness and Screen time are separate switches; the Life tab exists while at least one of them is on
- [x] **The menu and the settings follow**: Bedtime mode and Interval reminder entries hide with their features, and the Wellness, Screen time and Bedtime settings sections hide too — no switch for something that cannot run
- [x] Section index chips disappear with their sections
- [x] Five tests: alarms and the timer are always on, every other feature defaults to off, the Life hub needs an area, and every optional feature has a title and subtitle

## Shipped in 6.30.0 — theme is back

- [x] **Settings → Theme** is its own section again, always visible: **White**, **Dark**, **Auto** (follows the phone's dark theme)
- [x] Auto is the default, so a fresh install matches the phone; choosing White or Dark pins it
- [x] The theme control is out of the hidden Appearance section, so there is never a second copy of the same switch
- [x] The rest of Appearance (look, accent, 24-hour time, AMOLED, reduce motion) stays behind its flag, as before

## Shipped in 6.31.0 — the redesign

- [x] **Four tabs**: **Alarm · Clock · Focus · Life**. The world clock and the stopwatch are no longer tabs of their own; the Focus tab holds the timer, the interval reminder and the stopwatch behind one segmented pill (the pill only appears when more than one of them is switched on)
- [x] **Clock tab**: the world clock plus a one-tap **Nightstand clock** button (the full-screen AMOLED desk clock)
- [x] **Amber look**: true AMOLED black background, `#141416` cards, one soft amber accent (`#F59E0B`), `#E4E4E7` text and `#A1A1AA` muted text — the new default preset; the White / Dark / Auto switch still decides light or dark
- [x] **Tabular digits** (`tnum`) on every clock, timer and stopwatch number so a ticking clock never shifts its own layout
- [x] **Life summary strip**: open tasks, water and steps in one line above the area pills — only the areas that are switched on
- [x] Feature switches still decide what exists: Clock tab only with World clock, Life only with a Life area; Alarm and Focus are always there

## Shipped in 6.32.0 — hold to edit

- [x] **Hold a timer preset to edit it**: rename, change its time (±1 min, ±5 s) or delete it. A preset stays where it was in the row instead of jumping to the end
- [x] **Hold a task to edit it**: the task editor now opens on an existing task, so title, notes, date, time, priority, repeat and project can all be changed — and Save updates in place instead of making a copy
- [x] **The hint says so**: under the preset row, "Hold a preset to rename it, change its time or delete it" — the old "Remove last preset" button is gone
- [x] `Pill` takes an optional `onLongClick`, so any chip or pill in the app can get the same gesture
- [x] World clock rows and alarm rows already had hold-to-edit; they keep it
- [x] **The interval reminder makes a sound**: a new notification channel with the alarm ringtone on the alarm stream (a channel's sound cannot be changed after it exists, so the old silent one is deleted), vibration on, and the tone is also played directly when a reminder fires

## Shipped in 6.33.0 — an empty log explained

- [x] **Diagnostics says when log collection is off**: a banner with the reason an export is empty and a button to turn collection on
- [x] **The "disabled" line is actually written**: `setEnabled(false)` used to flip the switch first, so the line saying so was dropped by its own check
- [x] **Settings → Share logs** says "Nothing recorded yet — an export would be empty" instead of offering the action silently

## Shipped in 6.34.0 — the alarm time, checked

- [x] **Timing tests across the cases a naive solver gets wrong**: exact hour and minute, the year rollover, the spring-forward gap (02:30 becomes 03:30), the autumn overlap (fires at the first 02:30), a weekday that is not today, a skipped holiday, and a minute-by-minute sweep of a whole day that asserts the trigger is always in the future and always reads the set time
- [x] **The exact-alarm permission can be granted later**: the boot receiver now listens for `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`, so alarms already scheduled inexactly become exact without waiting for the next launch
- [x] **Snooze and Dismiss from the notification carry the alarm id**: if the ringing service was recreated between the ring and the tap, both actions used to do nothing — the new instance had no idea which alarm it was
- [x] Audited and found sound: `setAlarmClock` for exact triggers, the re-arm after a dismiss, the one-shot switch-off, the snooze limit, the reschedule on boot, time change and timezone change

## Shipped in 6.35.0 — what the 29 Dec log showed

- [x] **Startup work off the main thread**: the alarm reschedule, widget refresh, reminder reschedule and device metrics moved to IO — the logcat capture showed "Skipped 80 frames" and "Skipped 52 frames" at launch
- [x] **An epoch timestamp is never masked as a card number**: the card rule started at 13 digits, so roughly one alarm trigger value in ten came out as `[redacted]`; cards are 15-19 digits
- [x] A test for the exact timestamp that was redacted in the log

## Next — alarms

- [ ] **P1 M** Reliability check wizard: exact alarms, notifications, battery optimisation, DND — checked and explained in one screen
- [ ] **P1 M** Alarm history and missed-alarm recovery: record every ring, snooze and miss with the reason
- [x] **Done** Dismiss challenges (missions) — maths, typing, tiles, shapes, find, memory, shake, step
- [ ] **P2 L** Wake window: ring somewhere inside a range rather than on one minute
- [ ] **P2 M** Alarm groups and profiles (work / weekend / travel)
- [ ] **P2 M** Interval alarms: every N hours, every N days, medication schedules
- [ ] **P2 M** Holiday calendar import (.ics) so moving festivals fill themselves
- [ ] **P2 S** Pre-alarm heads-up notification
- [ ] **P3 S** Share one alarm as a QR code or deep link
- [ ] **P3 L** Location-aware alarms

## Next — timer, stopwatch, world clock

- [ ] **P1 M** Multiple simultaneous timers, each with its own notification
- [ ] **P1 M** Pomodoro / interval mode with rounds
- [ ] **P1 S** Timers that survive a reboot
- [ ] **P2 M** Meeting planner across the world-clock cities
- [ ] **P2 S** Sunrise and sunset per city, computed locally
- [ ] **P2 S** Stopwatch lap export as CSV or text
- [ ] **P3 S** Preset reordering, icons and colours

## Next — missions and sleep depth

- [ ] **P2 M** Camera missions: QR/barcode scan, take-a-photo, and pose-counted push-ups, squats and jumping jacks
- [ ] **P2 M** Sleep trends: weekly and monthly averages for snoring, movement and screen-off time
- [ ] **P2 S** Snore clip sharing and a "worst night" summary
- [ ] **P3 M** Bedtime reminder that pairs with the sleep recorder

## Next — outside the app window

- [x] **Done** Home-screen widgets: live analog clock, next alarm, alarm list, timer, stopwatch, holidays, presets
- [ ] **P2 M** World clock widget (multi-city)
- [ ] **P2 S** Quick Settings tile and lock-screen shortcuts
- [ ] **P2 S** Ongoing notification for a running stopwatch
- [ ] **P3 L** Wear OS companion

## Next — personalisation and accessibility

- [ ] **P1 M** Hindi and regional languages with the Android 13 per-app language picker
- [x] **Done** Any audio file as an alarm tone, with preview
- [ ] **P1 M** Accessibility pass: TalkBack labels, 200% text, high-contrast theme
- [ ] **P3 S** Per-alarm colour and icon
- [ ] **P3 S** Haptic pattern choice

## Next — wellness depth

- [x] **Done** Write workouts to Health Connect as an exercise session, not just read
- [ ] **P3 S** Heart-rate trend across the imported history (needs per-reading storage, not one value a day)
- [ ] **P2 M** Reminders for water, a walk and bedtime breathing
- [ ] **P2 S** Body measurements (weight, waist) with a trend line
- [ ] **P3 M** Guided audio meditation — needs recorded voice content, so it is not bundled today
- [ ] **P3 S** Wellness widget: today's steps and water on the home screen

## Next — data and care

- [ ] **P2 S** Password-protected backup
- [ ] **P2 S** Crash screen with a one-tap "send diagnostics"
- [ ] **P2 M** Compose UI smoke tests in CI
- [ ] **P3 S** Offline-only mode that disables the update check

## Release gate

- [ ] versionCode bumped, versionName updated
- [ ] CI green, `apksigner` reports the release certificate
- [ ] update installs over the previous version without uninstalling
- [ ] an alarm rings on a real device with the screen locked
- [x] `docs/index.html` lists every new feature in the same release
- [x] no placeholder, stub or sample data in the shipped build

Feature requests: [@osintgram_io](https://instagram.com/osintgram_io)
