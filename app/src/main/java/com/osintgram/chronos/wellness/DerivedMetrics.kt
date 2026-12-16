package com.osintgram.chronos.wellness

import kotlin.math.roundToInt

/**
 * What the phone can work out on its own, from the steps it actually counted.
 *
 * Health Connect is gone, and no phone measures distance, energy or sleep
 * stages by itself. Steps are real — they come from the step sensor — so
 * distance and energy are derived from them with a stated method, and every
 * screen that shows one says "estimated". Nothing here invents a measurement:
 * if there are no steps, there is no estimate.
 */
object DerivedMetrics {

    /** A default stride for an adult, used until a height is known. */
    const val DEFAULT_STRIDE_METRES = 0.762

    /**
     * Walking distance in metres.
     *
     * Stride is taken as 0.415 of height, which is the usual walking ratio; with
     * no height stored the default stride is used. Running strides are longer,
     * so a day with a run in it reads short — which is why the label says
     * estimated rather than measured.
     */
    fun distanceMetres(steps: Int, heightCm: Double = 0.0): Double {
        if (steps <= 0) return 0.0
        val stride = if (heightCm > 0.0) heightCm / 100.0 * 0.415 else DEFAULT_STRIDE_METRES
        return steps * stride
    }

    /**
     * Active energy in kilocalories, from steps and body weight.
     *
     * The usual rule of thumb is about 0.04 kcal per step for a 70 kg adult,
     * scaled by weight. It counts walking only: a gym session or a ride is not
     * in this number, and the screen says so.
     */
    fun activeKcal(steps: Int, weightKg: Double = 0.0): Double {
        if (steps <= 0) return 0.0
        val weight = if (weightKg > 0.0) weightKg else 70.0
        return steps * 0.04 * (weight / 70.0)
    }

    /** "5.2 km" / "840 m" — the way a distance reads. */
    fun formatDistance(metres: Double): String = when {
        metres <= 0.0 -> "—"
        metres >= 1000.0 -> String.format(java.util.Locale.US, "%.1f km", metres / 1000.0)
        else -> "${metres.roundToInt()} m"
    }

    /** "312 kcal" / "—". */
    fun formatKcal(kcal: Double): String =
        if (kcal <= 0.0) "—" else "${kcal.roundToInt()} kcal"
}
