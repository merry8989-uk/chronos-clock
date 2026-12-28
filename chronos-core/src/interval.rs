//! Interval reminders: when the next reminder should fire.
//!
//! A faithful port of the app's Kotlin `IntervalLogic` (`IntervalConfig.kt`),
//! including the overnight window rule: a window that closes before it opens
//! (e.g. 22:00 – 06:00) is one continuous window from last night to this
//! morning and then tonight again.

use chrono::{DateTime, Duration, LocalResult, NaiveDate, NaiveTime, Offset, TimeZone, Timelike};
use chrono_tz::Tz;

/// A reminder that repeats every so many minutes inside a daily window.
///
/// "Every 45 minutes between 9 in the morning and 9 at night" is one of these.
/// The window is what makes it useful rather than annoying: a reminder that
/// keeps firing at 3 am is a bug, not a feature.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct IntervalConfig {
    pub label: String,
    pub interval_minutes: u32,
    pub start_hour: u32,
    pub start_minute: u32,
    pub end_hour: u32,
    pub end_minute: u32,
    pub enabled: bool,
}

impl Default for IntervalConfig {
    fn default() -> Self {
        Self {
            label: "Break · water · stretch".to_string(),
            interval_minutes: 45,
            start_hour: 9,
            start_minute: 0,
            end_hour: 21,
            end_minute: 0,
            enabled: false,
        }
    }
}

impl IntervalConfig {
    /// Minutes since midnight when the window opens and closes.
    pub fn start_minute_of_day(&self) -> u32 {
        self.start_hour * 60 + self.start_minute
    }

    pub fn end_minute_of_day(&self) -> u32 {
        self.end_hour * 60 + self.end_minute
    }

    /// A window that closes before it opens runs past midnight.
    pub fn crosses_midnight(&self) -> bool {
        self.end_minute_of_day() <= self.start_minute_of_day()
    }

    pub fn is_valid(&self) -> bool {
        (1..=720).contains(&self.interval_minutes)
            && self.start_hour < 24
            && self.end_hour < 24
            && self.start_minute < 60
            && self.end_minute < 60
    }
}

/// The next instant after `now_ms` that a reminder should fire, or `None` when
/// the reminder is off or the config is not usable.
///
/// Inside the window the next one is simply one interval later; when that
/// would land past the end of the window, the reminder waits for the window
/// to open next rather than firing outside the hours the user chose.
pub fn next_trigger(now_ms: i64, config: &IntervalConfig, tz: Tz) -> Option<i64> {
    if !config.enabled || !config.is_valid() {
        return None;
    }

    let now = DateTime::from_timestamp_millis(now_ms)?.with_timezone(&tz);
    let today = now.date_naive();
    let interval_ms = i64::from(config.interval_minutes) * 60_000;

    if !config.crosses_midnight() {
        let start = resolve(tz, today, config.start_hour, config.start_minute)?;
        let end = resolve(tz, today, config.end_hour, config.end_minute)?;
        if now_ms < start {
            return Some(start);
        }
        if now_ms < end {
            let next = now_ms + interval_ms;
            return Some(if next <= end {
                next
            } else {
                resolve(tz, tomorrow(today)?, config.start_hour, config.start_minute)?
            });
        }
        return resolve(tz, tomorrow(today)?, config.start_hour, config.start_minute);
    }

    // A window that runs past midnight is two halves of one window: the
    // night that began yesterday (ending this morning) and tonight's, which
    // ends tomorrow morning. 2 am belongs to yesterday's window, not to a
    // start time later today.
    let morning_end = resolve(tz, today, config.end_hour, config.end_minute)?;
    let tonight_start = resolve(tz, today, config.start_hour, config.start_minute)?;
    let tomorrow_end = resolve(tz, tomorrow(today)?, config.end_hour, config.end_minute)?;
    let next = now_ms + interval_ms;

    Some(if now_ms < morning_end {
        if next <= morning_end {
            next
        } else {
            tonight_start
        }
    } else if now_ms < tonight_start {
        tonight_start
    } else if next <= tomorrow_end {
        next
    } else {
        resolve(tz, tomorrow(today)?, config.start_hour, config.start_minute)?
    })
}

/// Epoch milliseconds of a local wall-clock time on `date`.
///
/// `None` only if the time cannot be built at all. A DST fall-back (ambiguous
/// time) takes the earliest reading, as the app always has. A DST spring
/// forward (the wall time does not exist) is shifted forward by the length of
/// the gap, which is what Java's `atZone` does: the instant is the naive time
/// read with the offset that was in force before the transition.
fn resolve(tz: Tz, date: NaiveDate, hour: u32, minute: u32) -> Option<i64> {
    let naive = date.and_time(NaiveTime::from_hms_opt(hour, minute, 0)?);
    match tz.from_local_datetime(&naive) {
        LocalResult::Single(dt) => Some(dt.timestamp_millis()),
        LocalResult::Ambiguous(earliest, _) => Some(earliest.timestamp_millis()),
        LocalResult::None => {
            let before = tz
                .offset_from_local_datetime(&(naive - Duration::hours(24)))
                .earliest()?
                .fix();
            Some(naive.and_utc().timestamp_millis() - i64::from(before.local_minus_utc()) * 1000)
        }
    }
}

fn tomorrow(date: NaiveDate) -> Option<NaiveDate> {
    date.succ_opt()
}

/// "10:30 am" — the app's own 12-hour reading, lower case meridiem.
pub fn clock(hour: u32, minute: u32) -> String {
    let h = hour % 24;
    let m = minute % 60;
    let twelve = match h {
        0 => 12,
        h if h > 12 => h - 12,
        h => h,
    };
    let meridiem = if h < 12 { "am" } else { "pm" };
    format!("{twelve}:{m:02} {meridiem}")
}

/// "9:00 am – 9:00 pm" for the summary line.
pub fn window_label(config: &IntervalConfig) -> String {
    format!(
        "{} – {}",
        clock(config.start_hour, config.start_minute),
        clock(config.end_hour, config.end_minute)
    )
}

/// True when `now_ms` falls inside the reminder's active window.
///
/// The UI uses this for the "active now" state; the scheduler itself does not
/// need it because `next_trigger` already stays inside the window.
pub fn is_active_at(now_ms: i64, config: &IntervalConfig, tz: Tz) -> bool {
    if !config.enabled || !config.is_valid() {
        return false;
    }
    let Some(now) = DateTime::from_timestamp_millis(now_ms).map(|d| d.with_timezone(&tz)) else {
        return false;
    };
    let minute_of_day = now.hour() * 60 + now.minute();
    let start = config.start_minute_of_day();
    let end = config.end_minute_of_day();
    if config.crosses_midnight() {
        minute_of_day >= start || minute_of_day < end
    } else {
        minute_of_day >= start && minute_of_day < end
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use chrono_tz::America::New_York;
    use chrono_tz::Asia::Kolkata;

    fn at(tz: Tz, date: NaiveDate, hour: u32, minute: u32) -> i64 {
        resolve(tz, date, hour, minute).expect("a valid local time")
    }

    fn day() -> NaiveDate {
        NaiveDate::from_ymd_opt(2026, 12, 28).unwrap()
    }

    fn config(interval: u32, start_hour: u32, end_hour: u32, enabled: bool) -> IntervalConfig {
        IntervalConfig {
            label: "Test".to_string(),
            interval_minutes: interval,
            start_hour,
            start_minute: 0,
            end_hour,
            end_minute: 0,
            enabled,
        }
    }

    // --- the cases ported 1:1 from IntervalLogicTest.kt ---

    #[test]
    fn before_the_window_opens_the_next_reminder_is_the_opening_time() {
        let next = next_trigger(at(Kolkata, day(), 7, 0), &config(45, 9, 21, true), Kolkata);
        assert_eq!(next, Some(at(Kolkata, day(), 9, 0)));
    }

    #[test]
    fn inside_the_window_the_next_reminder_is_one_interval_later() {
        let next = next_trigger(at(Kolkata, day(), 10, 0), &config(45, 9, 21, true), Kolkata);
        assert_eq!(next, Some(at(Kolkata, day(), 10, 45)));
    }

    #[test]
    fn a_reminder_that_would_land_past_the_window_waits_for_tomorrow() {
        let next = next_trigger(at(Kolkata, day(), 20, 30), &config(45, 9, 21, true), Kolkata);
        assert_eq!(
            next,
            Some(at(Kolkata, day().succ_opt().unwrap(), 9, 0))
        );
    }

    #[test]
    fn a_reminder_landing_exactly_on_the_closing_time_still_fires() {
        let next = next_trigger(at(Kolkata, day(), 20, 15), &config(45, 9, 21, true), Kolkata);
        assert_eq!(next, Some(at(Kolkata, day(), 21, 0)));
    }

    #[test]
    fn after_the_window_the_next_reminder_is_tomorrows_opening_time() {
        let next = next_trigger(at(Kolkata, day(), 22, 0), &config(45, 9, 21, true), Kolkata);
        assert_eq!(next, Some(at(Kolkata, day().succ_opt().unwrap(), 9, 0)));
    }

    #[test]
    fn a_window_that_runs_past_midnight_is_treated_as_one_window() {
        let night = config(30, 22, 6, true);
        assert_eq!(
            next_trigger(at(Kolkata, day(), 22, 0), &night, Kolkata),
            Some(at(Kolkata, day(), 22, 30))
        );
        // 02:00 is inside the overnight window, so it is simply 30 minutes later.
        assert_eq!(
            next_trigger(at(Kolkata, day(), 2, 0), &night, Kolkata),
            Some(at(Kolkata, day(), 2, 30))
        );
        // 06:30 is past it; the next is tonight's opening.
        assert_eq!(
            next_trigger(at(Kolkata, day(), 6, 30), &night, Kolkata),
            Some(at(Kolkata, day(), 22, 0))
        );
    }

    #[test]
    fn an_off_reminder_has_no_next_trigger() {
        assert_eq!(
            next_trigger(at(Kolkata, day(), 10, 0), &config(45, 9, 21, false), Kolkata),
            None
        );
    }

    #[test]
    fn an_unusable_config_has_no_next_trigger() {
        assert_eq!(
            next_trigger(at(Kolkata, day(), 10, 0), &config(0, 9, 21, true), Kolkata),
            None
        );
        assert_eq!(
            next_trigger(at(Kolkata, day(), 10, 0), &config(721, 9, 21, true), Kolkata),
            None
        );
    }

    #[test]
    fn times_read_the_way_the_app_writes_them() {
        assert_eq!(clock(9, 0), "9:00 am");
        assert_eq!(clock(12, 0), "12:00 pm");
        assert_eq!(clock(0, 5), "12:05 am");
        assert_eq!(clock(21, 0), "9:00 pm");
        assert_eq!(window_label(&config(45, 9, 21, true)), "9:00 am – 9:00 pm");
    }

    // --- additional coverage: DST and active-window checks ---

    #[test]
    fn a_dst_spring_forward_day_still_resolves_local_times() {
        // 2026-03-08: clocks jump 02:00 -> 03:00 in New York.
        let dst_day = NaiveDate::from_ymd_opt(2026, 3, 8).unwrap();
        let next = next_trigger(
            at(New_York, dst_day, 8, 0),
            &config(45, 9, 21, true),
            New_York,
        );
        assert_eq!(next, Some(at(New_York, dst_day, 9, 0)));
        // 20:30 on that day: 45 min later is 21:15, past the window, so the
        // next reminder is 09:00 on the 9th (now in daylight time).
        let next = next_trigger(
            at(New_York, dst_day, 20, 30),
            &config(45, 9, 21, true),
            New_York,
        );
        assert_eq!(
            next,
            Some(at(New_York, NaiveDate::from_ymd_opt(2026, 3, 9).unwrap(), 9, 0))
        );
    }

    #[test]
    fn a_dst_fall_back_day_uses_the_earliest_reading() {
        // 2026-11-01: 01:30 happens twice in New York. The earliest one wins.
        let dst_day = NaiveDate::from_ymd_opt(2026, 11, 1).unwrap();
        let early = at(New_York, dst_day, 1, 30);
        let late = early + 3_600_000;
        assert!(early < late);
        let cfg = config(30, 0, 5, true);
        // From the early 01:30, 30 minutes later is 01:00 (the repeated hour).
        let next = next_trigger(early, &cfg, New_York);
        assert_eq!(next, Some(early + 30 * 60_000));
    }

    #[test]
    fn active_window_matches_the_window_edges() {
        let cfg = config(45, 9, 21, true);
        assert!(!is_active_at(at(Kolkata, day(), 8, 59), &cfg, Kolkata));
        assert!(is_active_at(at(Kolkata, day(), 9, 0), &cfg, Kolkata));
        assert!(is_active_at(at(Kolkata, day(), 20, 59), &cfg, Kolkata));
        assert!(!is_active_at(at(Kolkata, day(), 21, 0), &cfg, Kolkata));

        let night = config(30, 22, 6, true);
        assert!(is_active_at(at(Kolkata, day(), 23, 0), &night, Kolkata));
        assert!(is_active_at(at(Kolkata, day(), 5, 59), &night, Kolkata));
        assert!(!is_active_at(at(Kolkata, day(), 12, 0), &night, Kolkata));
    }

    #[test]
    fn midnight_wrapping_is_detected_from_the_minutes_of_day() {
        assert!(!config(45, 9, 21, true).crosses_midnight());
        assert!(config(30, 22, 6, true).crosses_midnight());
        assert!(config(30, 9, 9, true).crosses_midnight());
    }
}
