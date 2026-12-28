package com.osintgram.chronos.ui.screens

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as SystemSettings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.osintgram.chronos.interval.IntervalConfig
import com.osintgram.chronos.interval.IntervalLogic
import com.osintgram.chronos.interval.IntervalScheduler
import com.osintgram.chronos.interval.IntervalStore
import com.osintgram.chronos.ui.theme.ChronosType
import com.osintgram.chronos.ui.theme.Haptics
import com.osintgram.chronos.ui.theme.Radii
import com.osintgram.chronos.ui.theme.Spacing
import com.osintgram.chronos.ui.theme.StatusColors
import com.osintgram.chronos.ui.theme.pressable
import java.time.Instant
import java.time.ZoneId

private val INTERVAL_CHOICES = listOf(15, 30, 45, 60, 90)

/**
 * The interval reminder: a notification every so many minutes inside a daily
 * window — "every 45 minutes between 9 in the morning and 9 at night".
 *
 * Every change is saved and re-armed at once, so there is no Save button to
 * forget. The screen also says when the next one is due and whether the phone
 * will fire it exactly, because an exact alarm the user has not allowed is the
 * usual reason a reminder seems not to work.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntervalScreen(onBack: () -> Unit, embedded: Boolean = false) {
    val context = LocalContext.current
    var config by remember { mutableStateOf(IntervalStore.load(context)) }
    var labelDraft by remember { mutableStateOf(config.label) }

    fun apply(next: IntervalConfig) {
        config = next
        IntervalStore.save(context, next)
        IntervalScheduler.sync(context)
    }

    val exactAllowed = remember(config) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
    }
    val next = remember(config) {
        IntervalLogic.nextTrigger(System.currentTimeMillis(), config)
    }
    val nextLabel = next?.let { millis ->
        val zoned = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        IntervalLogic.clock(zoned.hour, zoned.minute)
    }

    // Inside the Focus tab the screen is one section of a segmented pill, so it
    // draws no Scaffold and no top bar of its own.
    val content: @Composable (PaddingValues) -> Unit = { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(
                start = Spacing.lg,
                end = Spacing.lg,
                top = Spacing.sm,
                bottom = Spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(Radii.lg),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Reminder on",
                                    style = ChronosType.title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (config.enabled && nextLabel != null) {
                                        "Next at $nextLabel · every ${config.intervalMinutes} min"
                                    } else {
                                        "Off — nothing is scheduled"
                                    },
                                    style = ChronosType.label,
                                    color = if (config.enabled) {
                                        StatusColors.success
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                            Switch(
                                checked = config.enabled,
                                onCheckedChange = { on ->
                                    Haptics.tick(context)
                                    apply(config.copy(enabled = on))
                                },
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(Radii.lg),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        Text(
                            text = "What the reminder says",
                            style = ChronosType.title,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(Spacing.sm))
                        OutlinedTextField(
                            value = labelDraft,
                            onValueChange = { text ->
                                labelDraft = text.take(60)
                                apply(config.copy(label = labelDraft.ifBlank { "Interval reminder" }))
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Radii.sm),
                        )
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(Radii.lg),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        Text(
                            text = "Every how many minutes",
                            style = ChronosType.title,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(Spacing.sm))
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            INTERVAL_CHOICES.forEach { minutes ->
                                val selected = config.intervalMinutes == minutes
                                Surface(
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    shape = RoundedCornerShape(Radii.md),
                                    modifier = Modifier.pressable {
                                        Haptics.tick(context)
                                        apply(config.copy(intervalMinutes = minutes))
                                    },
                                ) {
                                    Text(
                                        text = "$minutes",
                                        style = ChronosType.label,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(
                                            horizontal = Spacing.md,
                                            vertical = Spacing.sm,
                                        ),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(Spacing.sm))
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            OutlinedButton(
                                onClick = {
                                    Haptics.tick(context)
                                    apply(
                                        config.copy(
                                            intervalMinutes = (config.intervalMinutes - 5).coerceAtLeast(1),
                                        ),
                                    )
                                },
                                contentPadding = PaddingValues(
                                    horizontal = Spacing.md,
                                    vertical = Spacing.sm,
                                ),
                            ) { Text("− 5", style = ChronosType.label) }
                            OutlinedButton(
                                onClick = {
                                    Haptics.tick(context)
                                    apply(
                                        config.copy(
                                            intervalMinutes = (config.intervalMinutes + 5).coerceAtMost(720),
                                        ),
                                    )
                                },
                                contentPadding = PaddingValues(
                                    horizontal = Spacing.md,
                                    vertical = Spacing.sm,
                                ),
                            ) { Text("+ 5", style = ChronosType.label) }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(Radii.lg),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        Text(
                            text = "Active hours",
                            style = ChronosType.title,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = IntervalLogic.windowLabel(config) +
                                if (config.crossesMidnight) " (runs past midnight)" else "",
                            style = ChronosType.label,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(Spacing.sm))
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            OutlinedButton(
                                onClick = {
                                    Haptics.tick(context)
                                    apply(config.copy(startHour = (config.startHour + 23) % 24))
                                },
                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                            ) { Text("Start −", style = ChronosType.label) }
                            OutlinedButton(
                                onClick = {
                                    Haptics.tick(context)
                                    apply(config.copy(startHour = (config.startHour + 1) % 24))
                                },
                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                            ) { Text("Start +", style = ChronosType.label) }
                        }
                        Spacer(Modifier.height(Spacing.sm))
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            OutlinedButton(
                                onClick = {
                                    Haptics.tick(context)
                                    apply(config.copy(endHour = (config.endHour + 23) % 24))
                                },
                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                            ) { Text("End −", style = ChronosType.label) }
                            OutlinedButton(
                                onClick = {
                                    Haptics.tick(context)
                                    apply(config.copy(endHour = (config.endHour + 1) % 24))
                                },
                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                            ) { Text("End +", style = ChronosType.label) }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        Haptics.tick(context)
                        IntervalScheduler.showReminder(context, config, test = true)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = Spacing.md),
                ) { Text("Send a test reminder", style = ChronosType.body) }
            }

            if (!exactAllowed) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(Radii.md),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(Spacing.md)) {
                            Text(
                                text = "Exact alarms are not allowed",
                                style = ChronosType.title,
                                color = StatusColors.warning,
                            )
                            Spacer(Modifier.height(Spacing.xs))
                            Text(
                                text = "Without this the phone may move a reminder by a few minutes " +
                                    "to save battery.",
                                style = ChronosType.label,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(Spacing.sm))
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                SystemSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                                Uri.parse("package:${context.packageName}"),
                                            ),
                                        )
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                            ) { Text("Allow exact alarms", style = ChronosType.label) }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "The reminder chains itself: when one fires it arms the next, so it " +
                        "keeps exact timing in sleep mode. It comes back after a restart.",
                    style = ChronosType.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (embedded) {
        content(PaddingValues(top = Spacing.sm))
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text("Interval reminder") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                )
            },
        ) { padding -> content(padding) }
    }
}
