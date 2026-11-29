# Chronos — control audit

The app's job is to control the phone: ring an alarm on a sleeping device, keep
a timer honest, keep widgets on time, hold a bedtime window. This is what the
audit found, what was fixed, and what is still open. Each item names the file so
the claim can be checked.

## Fixed

| # | Defect | Why it mattered | Fix |
|---|--------|-----------------|-----|
| 1 | `AlarmService` never held a wake lock | A foreground service does not keep the CPU awake. On a phone asleep for hours the tone and the ring screen could arrive minutes late — the classic "my alarm did not go off" | `PARTIAL_WAKE_LOCK` held only while ringing, released in `stopRinging()` and `onDestroy()`, with a 30-minute timeout as a safety net |
| 2 | Android 14 can refuse the full-screen alarm and the app never checked | The alarm then rings with only a notification and cannot be dismissed from a locked screen, which looks exactly like a broken alarm | `NotificationManager.canUseFullScreenIntent()` checked when ringing, logged in words, and surfaced in **Special access** with a Fix action |
| 3 | The timer ended in a coroutine `delay` | `delay` does not run in deep sleep, so a 20-minute timer finished late — or when the phone was picked up | An exact `AlarmManager` alarm at the end time, delivered to `TimerFinishReceiver`, which starts the service so the sound still happens; cancelled on pause, stop, reset and destroy |
| 4 | The widget minute tick used `setRepeating` | Inexact since Android 4.4 and deferred further in Doze, so a clock widget could sit a minute or two behind | `setExact` with a `setAndAllowWhileIdle` fallback when exact alarms are not allowed; each tick arms the next one |
| 5 | A reboot lost the widget tick and the task reminders | `AlarmManager` forgets everything on boot; the clock widgets sat frozen until touched | `BootReceiver` re-arms alarms, the bedtime window, the widget tick, the task reminders and the keep-alive service |
| 6 | Bedtime forced Do Not Disturb back to "all" in the morning | Someone who lives on priority-only would find their phone loud after the first night — the app silently undid their choice | The previous filter is stored before bedtime and restored after it |
| 7 | `BootReceiver` had a misindented body from an earlier edit | Hard to read, easy to break next time | Rewritten with one action per line and a comment saying why each re-arm is needed |

## Open — found, not yet fixed

| # | Finding | Risk | Next step |
|---|---------|------|-----------|
| 8 | `AlarmScheduler` re-schedules everything on every launch and on every boot (85 times in three days in one log) | Battery, and a lot of log noise | Log only when the armed set changes |
| 9 | `UsageSource.foregroundMillisToday` builds the whole day model to answer about one package | On a busy phone this is a full day scan per call | A targeted `queryEvents` for one package |
| 10 | `nextTriggerMillis` ignores `alarm.enabled` and does not clamp an out-of-range hour | A corrupt stored alarm throws inside the scheduler | Clamp in `fromJson`, return null when disabled |
| 11 | `meridiem()` reads the raw hour while `timeText()` clamps it | `hour = 25` shows "23:59 pm" | Clamp in both |
| 12 | `repeatDays` from JSON is not filtered to 1..7 | Values outside the range silently never match | Filter in `fromJson` |
| 13 | `WorkoutSection` discards nothing now, but `WellnessSync.cancel()` has no caller | Dead code | Delete or wire it |
| 14 | `MainActivity` requests `POST_NOTIFICATIONS` once at launch | A user who declines never sees the alarms' notifications explained | A row in Special access with its state |
| 15 | Receivers do work in `onReceive` without `goAsync` | On a slow device a receiver can be killed mid-work | `goAsync` for the boot path |

## How this was verified

`./gradlew assembleDebug` and `testDebugUnitTest` run in CI on every change; the
design-token gate runs before them. The device behaviours above — a wake lock
being honoured, a full-screen intent appearing, an alarm firing through Doze —
cannot be proven in CI and are listed as device checks, not claims.
