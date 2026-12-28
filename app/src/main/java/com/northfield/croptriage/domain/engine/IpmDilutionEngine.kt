package com.northfield.croptriage.domain.engine

import com.northfield.croptriage.domain.model.DilutionCalculation
import com.northfield.croptriage.domain.model.OrganicInput
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

data class DilutionRequest(
    val input: OrganicInput,
    val tankVolume: Double,
    val isMetric: Boolean,
    val isActiveRate: Boolean,
    val appliedAtMillis: Long,
    val plannedSprayHour24: Int,
)

object IpmDilutionEngine {
    private const val MILLIS_PER_DAY = 86_400_000L
    private const val TSP_PER_TBSP = 3.0
    private const val TSP_PER_FL_OZ = 6.0
    private const val ML_PER_TSP = 4.92892
    private const val LITERS_PER_GAL = 3.78541
    private const val BEE_FORAGE_START_HOUR = 7
    private const val BEE_FORAGE_END_HOUR = 18

    fun calculate(request: DilutionRequest): DilutionCalculation {
        val input = request.input
        val safeVolume =
            if (request.tankVolume.isFinite()) {
                request.tankVolume.coerceIn(0.1, 500.0)
            } else {
                1.0
            }
        val clampedHour = request.plannedSprayHour24.coerceIn(0, 23)

        val dosePrimaryDisplay: String
        val doseMetricDisplay: String

        if (request.isMetric) {
            val rateMlPerL = if (request.isActiveRate) input.mlPerLiterActive else input.mlPerLiterPreventive
            val totalMl = safeVolume * rateMlPerL
            val totalTsp = totalMl / ML_PER_TSP
            doseMetricDisplay = String.format(Locale.US, "%.1f mL", totalMl)
            dosePrimaryDisplay = formatUsDose(totalTsp)
        } else {
            val rateTspPerGal = if (request.isActiveRate) input.activeRateTspPerGal else input.preventiveRateTspPerGal
            val totalTsp = safeVolume * rateTspPerGal
            val totalMl = totalTsp * ML_PER_TSP
            dosePrimaryDisplay = formatUsDose(totalTsp)
            doseMetricDisplay = String.format(Locale.US, "%.1f mL", totalMl)
        }

        val safeHarvestMillis = request.appliedAtMillis + input.phiDays.toLong() * MILLIS_PER_DAY
        val pollinatorWarning =
            input.beeToxicityHigh &&
                clampedHour in BEE_FORAGE_START_HOUR..BEE_FORAGE_END_HOUR

        val equivalentOpposite =
            if (request.isMetric) {
                String.format(Locale.US, "%.2f gal", safeVolume / LITERS_PER_GAL)
            } else {
                String.format(Locale.US, "%.1f L", safeVolume * LITERS_PER_GAL)
            }

        val mixInstructions = "${input.surfactantMixNote} (Tank equivalent: $equivalentOpposite)"

        return DilutionCalculation(
            input = input,
            tankVolume = safeVolume,
            isMetric = request.isMetric,
            isActiveRate = request.isActiveRate,
            dosePrimaryDisplay = dosePrimaryDisplay,
            doseMetricDisplay = doseMetricDisplay,
            phiDays = input.phiDays,
            safeHarvestEpochMillis = safeHarvestMillis,
            pollinatorWarning = pollinatorWarning,
            mixInstructions = mixInstructions,
        )
    }

    fun formatUsDose(totalTsp: Double): String =
        when {
            totalTsp >= TSP_PER_FL_OZ * 2.0 -> {
                val flOz = totalTsp / TSP_PER_FL_OZ
                String.format(Locale.US, "%.2f fl oz (%.1f tsp)", flOz, totalTsp)
            }
            totalTsp >= TSP_PER_TBSP -> {
                val tbsp = totalTsp / TSP_PER_TBSP
                String.format(Locale.US, "%.1f tbsp (%.1f tsp)", tbsp, totalTsp)
            }
            else -> String.format(Locale.US, "%.1f tsp", totalTsp)
        }

    fun remainingPhiDays(
        safeHarvestMillis: Long,
        nowMillis: Long,
    ): Int {
        val diff = safeHarvestMillis - nowMillis
        if (diff <= 0L) return 0
        return max(1, ceil(diff.toDouble() / MILLIS_PER_DAY.toDouble()).toInt())
    }
}
