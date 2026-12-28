package com.osintgram.chronos.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.osintgram.chronos.data.Feature
import com.osintgram.chronos.data.FeatureFlags
import com.osintgram.chronos.ui.components.Pill
import com.osintgram.chronos.ui.theme.Haptics
import com.osintgram.chronos.ui.theme.Spacing

/** The three things the Focus tab holds, in the order the pill shows them. */
private enum class FocusArea(val label: String, val feature: Feature) {
    Timer("Timer", Feature.Timer),
    Intervals("Intervals", Feature.Interval),
    Stopwatch("Stopwatch", Feature.Stopwatch),
}

/**
 * The Focus tab: one countdown, the repeating reminder and a stopwatch behind a
 * single segmented pill.
 *
 * The timer is always here. Intervals and the stopwatch appear in the pill only
 * when their feature is switched on, and with a single area the pill is not
 * drawn at all — a chooser with one choice is noise.
 */
@Composable
fun FocusScreen() {
    val context = LocalContext.current
    val areas = FocusArea.entries.filter { FeatureFlags.isEnabled(it.feature) }
    var area by rememberSaveable { mutableStateOf(areas.first().name) }
    val current = areas.firstOrNull { it.name == area } ?: areas.first()

    Column(modifier = Modifier.fillMaxSize()) {
        if (areas.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Spacing.sm),
            ) {
                areas.forEach { entry ->
                    val active = entry == current
                    Pill(
                        text = entry.label,
                        selected = active,
                        onClick = {
                            if (!active) Haptics.tick(context)
                            area = entry.name
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        when (current) {
            FocusArea.Timer -> TimerScreen()
            FocusArea.Intervals -> IntervalScreen(onBack = {}, embedded = true)
            FocusArea.Stopwatch -> StopwatchScreen()
        }
    }
}
