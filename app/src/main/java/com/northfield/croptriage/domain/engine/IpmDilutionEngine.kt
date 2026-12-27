package com.northfield.croptriage.domain.engine

import com.northfield.croptriage.domain.model.DilutionCalculation
import com.northfield.croptriage.domain.model.OrganicInput
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

object IpmDilutionEngine {
    private const val MILLIS_PER_DAY = 86_400_000L
    private const val TSP_PER_TBSP = 3.0
    private const val TSP_PER_FL_OZ = 6.0
    private const val ML_PER_TSP = 4.92892
    private const val LITERS_PER_GAL = 3.78541
    private const val BEE_FORAGE_START_HOUR = 7
    private const val BEE_FORAGE_END_HOUR = 18

    fun calculate(
        input: OrganicInput,
        tankVolume: Double,
        isMetric: Boolean,
        isActiveRate: Boolean,
        appliedAtMillis: Long,
        plannedSprayHour24: Int,
    ): DilutionCalculation {
        val safeVolume = if (tankVolume.isFinite()) tankVolume.coerceIn(0.1, 500.0) else 1.0
        val clampedHour = plannedSprayHour24.coerceIn(0, 23)

        val dosePrimaryDisplay: String
        val doseMetricDisplay: String

        if (isMetric) {
            val rateMlPerL = if (isActiveRate) input.mlPerLiterActive else input.mlPerLiterPreventive
            val totalMl = safeVolume * rateMlPerL
            val totalTsp = totalMl / ML_PER_TSP
            doseMetricDisplay = String.format(Locale.US, "%.1f mL", totalMl)
            dosePrimaryDisplay = formatUsDose(totalTsp)
        } else {
            val rateTspPerGal = if (isActiveRate) input.activeRateTspPerGal else input.preventiveRateTspPerGal
            val totalTsp = safeVolume * rateTspPerGal
            val totalMl = totalTsp * ML_PER_TSP
            dosePrimaryDisplay = formatUsDose(totalTsp)
            doseMetricDisplay = String.format(Locale.US, "%.1f mL", totalMl)
        }

        val safeHarvestMillis = appliedAtMillis + input.phiDays.toLong() * MILLIS_PER_DAY
        val pollinatorWarning = input.beeToxicityHigh && clampedHour in BEE_FORAGE_START_HOUR..BEE_FORAGE_END_HOUR

        val equivalentOpposite = if (isMetric) {
            String.format(Locale.US, "%.2f gal", safeVolume / LITERS_PER_GAL)
        } else {
            String.format(Locale.US, "%.1f L", safeVolume * LITERS_PER_GAL)
        }

        val mixInstructions = "${input.surfactantMixNote} (Tank equivalent: $equivalentOpposite)"

        return DilutionCalculation(
            input = input,
            tankVolume = safeVolume,
            isMetric = isMetric,
            isActiveRate = isActiveRate,
            dosePrimaryDisplay = dosePrimaryDisplay,
            doseMetricDisplay = doseMetricDisplay,
            phiDays = input.phiDays,
            safeHarvestEpochMillis = safeHarvestMillis,
            pollinatorWarning = pollinatorWarning,
            mixInstructions = mixInstructions,
        )
    }

    fun formatUsDose(totalTsp: Double): String {
        if (totalTsp >= TSP_PER_FL_OZ * 2.0) {
            val flOz = totalTsp / TSP_PER_FL_OZ
            return String.format(Locale.US, "%.2f fl oz (%.1f tsp)", flOz, totalTsp)
        }
        if (totalTsp >= TSP_PER_TBSP) {
            val tbsp = totalTsp / TSP_PER_TBSP
            return String.format(Locale.US, "%.1f tbsp (%.1f tsp)", tbsp, totalTsp)
        }
        return String.format(Locale.US, "%.1f tsp", totalTsp)
    }

    fun remainingPhiDays(safeHarvestMillis: Long, nowMillis: Long): Int {
        val diff = safeHarvestMillis - nowMillis
        if (diff <= 0L) return 0
        return max(1, ceil(diff.toDouble() / MILLIS_PER_DAY.toDouble()).toInt())
    }
}
