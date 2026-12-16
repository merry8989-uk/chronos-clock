package com.osintgram.chronos.wellness

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.osintgram.chronos.data.Settings
import com.osintgram.chronos.diagnostics.DiagnosticsLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * The background half of the Health Connect sync.
 *
 * A six-hourly WorkManager job reads today's steps, water and sleep and folds
 * them into today's record. It needs the background read permission — without
 * it, Health Connect only answers while the app is on screen, so the worker
 * exits quietly instead of failing.
 */
object WellnessSync {

    const val WORK_NAME = "wellness-health-sync"
    private const val INTERVAL_HOURS = 6L

    /** Folds a reading into today's record. Values only ever go up. */
    suspend fun apply(context: Context, snapshot: HealthConnectSource.Snapshot) {
        val today = WellnessLogic.todayKey()
        withContext(Dispatchers.Main) {
            WellnessStore.updateDay(today) { day ->
                WellnessLogic.mergeHealthSnapshot(
                    day = day,
                    steps = snapshot.steps,
                    waterMl = snapshot.waterMl,
                    sleepMinutes = snapshot.sleepMinutes,
                )
            }
            // The vitals arrive as individual records, so they are written
            // straight to the store through the same setters the UI uses.
            snapshot.restingBpm?.let { WellnessStore.setRestingHeartRate(it, today) }
            snapshot.spo2Percent?.let { WellnessStore.setSpo2(it, today) }
            snapshot.weightKg?.let { WellnessStore.setWeightKg(it, today) }
            if (snapshot.asleepMin != null || snapshot.awakeMin != null) {
                WellnessStore.setSleepStages(
                    deep = 0,
                    light = snapshot.asleepMin ?: 0,
                    rem = 0,
                    awake = snapshot.awakeMin ?: 0,
                    date = today,
                )
            }
        }
    }

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<WellnessSyncWorker>(INTERVAL_HOURS, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build(),
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .addTag(WORK_NAME)
            .build()
        runCatching {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
            DiagnosticsLogger.log("WellnessSync", "Scheduled every ${INTERVAL_HOURS}h")
        }.onFailure {
            DiagnosticsLogger.log("WellnessSync", "Could not schedule sync: ${it.message}")
        }
    }

    fun cancel(context: Context) {
        runCatching { WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME) }
        DiagnosticsLogger.log("WellnessSync", "Cancelled")
    }

    /**
     * Always scheduled: the worker records the day's step baseline even when
     * Health Connect sync is off, and only the Health Connect half of the work
     * is skipped. Without this, a day's steps could only ever be counted from
     * the moment the app was opened.
     */
    /**
     * Schedules the Health Connect read, unless the integration is off.
     *
     * Off in this build: the job is cancelled instead of scheduled, so nothing
     * runs in the background and nothing can ask for Health Connect permissions.
     */
    fun scheduleIfEnabled(context: Context) {
        if (!com.osintgram.chronos.data.Settings.healthConnectEnabled.value) {
            cancel(context)
            return
        }
        schedule(context)
    }
}

/**
 * Reads today's Health Connect numbers in the background. Every reason it
 * cannot work is a quiet success rather than a retry loop — there is nothing to
 * retry when the user has not granted the permission.
 */
class WellnessSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // A stale queued job from an older build must not read anything.
        if (!com.osintgram.chronos.data.Settings.healthConnectEnabled.value) return Result.success()
        val context = applicationContext

        // The step counter reports steps since boot, so a baseline recorded
        // near midnight is what makes tomorrow's count start at zero.
        StepCounter.ensureDailyBaseline(context)
        // A counter can be sampled at any time; the detector cannot, so this is
        // counter-only. With the background service on, the live tracker is the
        // source of truth and this is skipped.
        if (!StepTracker.running && StepCounter.sensorKind(context) == StepCounter.SENSOR_COUNTER) {
            StepCounter.readCumulativeOnce(context)?.let { cumulative ->
                val today = WellnessLogic.todayKey()
                val bootedToday = StepCounter.bootedSinceMidnight()
                val stored = WellnessStore.stepBaseline(today)
                val baseline = WellnessLogic.resolveStepBaseline(cumulative, stored, bootedToday)
                if (stored == null || cumulative < stored) {
                    WellnessStore.setStepBaseline(baseline, today)
                }
                val delta = WellnessLogic.stepDelta(cumulative, baseline)
                if (WellnessStore.day(today).steps != delta) WellnessStore.setSteps(delta, today)
                DiagnosticsLogger.log(
                    "StepCounter",
                    "worker snapshot cumulative=$cumulative baseline=$baseline today=$delta",
                )
            }
        }

        if (!Settings.healthConnectSync.value) return Result.success()
        if (HealthConnectSource.status(context) != HealthConnectSource.Status.Ready) {
            return Result.success()
        }
        if (!HealthConnectSource.granted(context)) return Result.success()
        if (!HealthConnectSource.hasBackground(context)) {
            DiagnosticsLogger.log("WellnessSync", "Background read not granted, skipping")
            return Result.success()
        }
        val snapshot = HealthConnectSource.readToday(context)
            ?: return Result.retry()
        WellnessSync.apply(context, snapshot)
        WellnessStore.mergeActivities(HealthConnectSource.readActivities(context))
        DiagnosticsLogger.log(
            "WellnessSync",
            "Synced steps=${snapshot.steps} water=${snapshot.waterMl} sleep=${snapshot.sleepMinutes}",
        )
        return Result.success()
    }
}
