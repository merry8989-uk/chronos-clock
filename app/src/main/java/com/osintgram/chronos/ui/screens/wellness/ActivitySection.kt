package com.osintgram.chronos.ui.screens.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.osintgram.chronos.ui.components.EmptyState
import com.osintgram.chronos.ui.components.LoadingState
import com.osintgram.chronos.ui.screens.WellnessLabel
import com.osintgram.chronos.ui.screens.WellnessNote
import com.osintgram.chronos.ui.theme.ChronosType
import com.osintgram.chronos.ui.theme.Haptics
import com.osintgram.chronos.ui.theme.Radii
import com.osintgram.chronos.ui.theme.Spacing
import com.osintgram.chronos.wellness.ActivitySession
import com.osintgram.chronos.wellness.HealthConnectSource
import com.osintgram.chronos.wellness.WellnessStore
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The height a read state occupies while Health Connect is being read, so the
 * spinner sits where the numbers will appear instead of shifting the list.
 */
private val LoadingBlockHeight = 96.dp

/**
 * Activity that other apps already recorded.
 *
 * Chronos does not run its own ride or gym tracker. On Android the phone
 * already has one place where Google Fit, Samsung Health, a watch and a bike
 * computer all write what they measured — Health Connect — so this screen reads
 * exercise sessions, distance and active energy from there. When nothing has
 * been recorded it says so instead of inventing a number.
 */
@Composable
fun ActivitySection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var distanceMeters by remember { mutableStateOf<Double?>(null) }
    var energyKcal by remember { mutableStateOf<Double?>(null) }
    var granted by remember { mutableStateOf(false) }

    val sessions = remember(refresh) { WellnessStore.allActivities() }

    LaunchedEffect(refresh) {
        granted = HealthConnectSource.granted(context)
        if (!granted) return@LaunchedEffect
        val today = HealthConnectSource.readToday(context)
        distanceMeters = today?.distanceMeters
        energyKcal = today?.energyKcal
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = Spacing.lg,
            end = Spacing.lg,
            top = Spacing.xs,
            bottom = Spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item { WellnessLabel("TODAY, FROM YOUR PHONE") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                ActivityTile(
                    icon = Icons.Filled.DirectionsWalk,
                    value = distanceMeters?.let { formatDistance(it) } ?: "—",
                    label = "distance",
                    modifier = Modifier.weight(1f),
                )
                ActivityTile(
                    icon = Icons.Filled.LocalFireDepartment,
                    value = energyKcal?.let { "${it.toInt()} kcal" } ?: "—",
                    label = "active energy",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (!com.osintgram.chronos.data.Settings.healthConnectEnabled.value) {
            item {
                WellnessNote(
                    "Activity is tracked on this phone: steps come from the step sensor, and " +
                        "the sessions you log yourself. Distance and energy on Today are worked " +
                        "out from your steps, so they are estimates.",
                )
            }
        }
        if (com.osintgram.chronos.data.Settings.healthConnectEnabled.value && !granted) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(Radii.lg),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        Text(
                            text = "Health Connect is not connected",
                            style = ChronosType.title,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        WellnessNote(
                            "Walks, rides, runs and gym sessions reach Chronos through Health " +
                                "Connect — the same place Google Fit, Samsung Health and your watch " +
                                "write to. Connect it on the Today card, then come back here.",
                        )
                    }
                }
            }
        }

        item { WellnessLabel("RECORDED ACTIVITY") }
        // The same busy flag the Sync button sets, so the read state is the one
        // the screen already had rather than a second, competing one.
        if (busy) {
            item {
                LoadingState(
                    label = "Reading Health Connect…",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(LoadingBlockHeight),
                )
            }
        }
        if (sessions.isEmpty() && !busy) {
            item {
                EmptyState(
                    title = "No workouts recorded yet",
                    subtitle = if (granted) {
                        "No workout recorded by another app in the last week. Sync from Health " +
                            "Connect below to pull in what your phone or watch already saved."
                    } else {
                        "Nothing to show yet — connect Health Connect on the Today card first, " +
                            "then sync from the button below."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.md),
                )
            }
        } else {
            items(sessions, key = { it.id }) { session -> ActivityRow(session) }
        }

        if (com.osintgram.chronos.data.Settings.healthConnectEnabled.value) {
            item {
                // The one action on this screen: a full-width, filled Sync button,
                // because everything else here is read-only.
                Button(
                    onClick = {
                        Haptics.tick(context)
                        scope.launch {
                            busy = true
                            val read = HealthConnectSource.readActivities(context)
                            WellnessStore.mergeActivities(read)
                            refresh++
                            message = when {
                                !granted -> "Connect Health Connect first"
                                read.isEmpty() -> "Nothing new from Health Connect"
                                else -> "${read.size} session(s) synced"
                            }
                            busy = false
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.md),
                ) {
                    Icon(
                        Icons.Filled.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Text("Sync from Health Connect", style = ChronosType.label)
                }
                if (message.isNotBlank()) {
                    Spacer(Modifier.height(Spacing.xs))
                    Text(
                        text = message,
                        style = ChronosType.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(Spacing.xs))
                WellnessNote(
                    "These sessions are read from Health Connect and stored with the rest of your " +
                        "wellness data, so the backup file carries them too. Chronos never writes a " +
                        "session you did not record.",
                )
            }
        }
    }
}

@Composable
private fun ActivityTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Radii.lg),
        modifier = modifier,
    ) {
        Column(Modifier.padding(Spacing.md)) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = value,
                style = ChronosType.numeric,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = ChronosType.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ActivityRow(session: ActivitySession) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Radii.md),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    iconFor(session),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    text = session.label,
                    style = ChronosType.body,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${whenLabel(session.startAt)} · ${session.minutes} min",
                    style = ChronosType.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = session.source,
                style = ChronosType.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * A rough icon for the session. Chosen from the readable label rather than the
 * raw Health Connect type code, so an unknown code cannot pick the wrong icon
 * and the two can never disagree.
 */
private fun iconFor(session: ActivitySession): ImageVector {
    val label = session.label.lowercase(Locale.US)
    return when {
        label.contains("cycl") || label.contains("bike") -> Icons.Filled.DirectionsBike
        label.contains("run") || label.contains("treadmill") -> Icons.Filled.DirectionsRun
        label.contains("yoga") || label.contains("swim") -> Icons.Filled.SelfImprovement
        label.contains("strength") || label.contains("gym") -> Icons.Filled.FitnessCenter
        else -> Icons.Filled.DirectionsWalk
    }
}

private val WHEN_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.ENGLISH)

private fun whenLabel(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(WHEN_FORMAT)

private fun formatDistance(meters: Double): String =
    if (meters >= 1000) String.format(Locale.US, "%.1f km", meters / 1000.0)
    else "${meters.toInt()} m"
