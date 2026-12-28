package com.osintgram.chronos.data

/**
 * The features a person can switch on and off.
 *
 * Alarms and the timer are the clock itself, so they are always there. Every
 * other part of the app is a choice: off by default, so a fresh install is a
 * clock — and one tap in Settings turns on only what is wanted.
 */
enum class Feature(
    val id: String,
    val title: String,
    val subtitle: String,
    /** Core features have no switch; they are the app's reason to exist. */
    val core: Boolean = false,
) {
    Alarm("alarm", "Alarms", "Alarm clock with wake-up missions", core = true),
    Timer("timer", "Timer", "Countdown and presets", core = true),
    WorldClock("world_clock", "World clock", "Times around the world"),
    Stopwatch("stopwatch", "Stopwatch", "Laps and splits"),
    Tasks("tasks", "Tasks", "To-do, projects and checklists"),
    Wellness("wellness", "Wellness", "Steps, water, sleep, body, sadhana, guided practice"),
    ScreenTime("screen_time", "Screen time", "App usage, charts and notification counts"),
    Interval("interval", "Interval reminder", "A reminder every so many minutes"),
    Bedtime("bedtime", "Bedtime mode", "A quiet window with Do Not Disturb"),
}

/**
 * Whether a feature is on, read from the settings that store the answer.
 *
 * One place decides, so the navigation, the screens and the settings all agree.
 */
object FeatureFlags {

    fun isEnabled(feature: Feature): Boolean = when (feature) {
        Feature.Alarm, Feature.Timer -> true
        Feature.WorldClock -> Settings.featureWorldClock.value
        Feature.Stopwatch -> Settings.featureStopwatch.value
        Feature.Tasks -> Settings.featureTasks.value
        Feature.Wellness -> Settings.featureWellness.value
        Feature.ScreenTime -> Settings.featureScreenTime.value
        Feature.Interval -> Settings.featureInterval.value
        Feature.Bedtime -> Settings.featureBedtime.value
    }

    /** The Life hub exists only when at least one of its areas is on. */
    fun hasLifeHub(): Boolean =
        isEnabled(Feature.Tasks) || isEnabled(Feature.Wellness) || isEnabled(Feature.ScreenTime)

    /** The optional features, in the order Settings lists them. */
    fun optional(): List<Feature> = Feature.entries.filter { !it.core }

    /** Turns one optional feature on or off. Core features have no switch. */
    fun set(feature: Feature, enabled: Boolean) {
        when (feature) {
            Feature.WorldClock -> Settings.featureWorldClock.set(enabled)
            Feature.Stopwatch -> Settings.featureStopwatch.set(enabled)
            Feature.Tasks -> Settings.featureTasks.set(enabled)
            Feature.Wellness -> Settings.featureWellness.set(enabled)
            Feature.ScreenTime -> Settings.featureScreenTime.set(enabled)
            Feature.Interval -> Settings.featureInterval.set(enabled)
            Feature.Bedtime -> Settings.featureBedtime.set(enabled)
            Feature.Alarm, Feature.Timer -> Unit
        }
    }
}
