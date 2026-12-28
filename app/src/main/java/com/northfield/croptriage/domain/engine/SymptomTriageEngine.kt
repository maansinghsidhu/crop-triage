package com.northfield.croptriage.domain.engine

import com.northfield.croptriage.domain.model.CanopyZone
import com.northfield.croptriage.domain.model.CropSpecies
import com.northfield.croptriage.domain.model.DiagnosisCategory
import com.northfield.croptriage.domain.model.FieldClue
import com.northfield.croptriage.domain.model.PathologyCondition
import com.northfield.croptriage.domain.model.PathologyMatch
import com.northfield.croptriage.domain.model.SymptomPattern
import com.northfield.croptriage.domain.model.TriageEvaluation

object SymptomTriageEngine {
    fun evaluate(
        cropId: String,
        zone: CanopyZone,
        pattern: SymptomPattern,
        clues: Set<FieldClue>,
    ): TriageEvaluation {
        val crop = CropCatalog.findCrop(cropId)
        val ranked =
            CropCatalog.conditions
                .map { condition -> scoreCondition(crop, condition, zone, pattern, clues) }
                .sortedByDescending { it.confidencePercent }

        val primary = ranked.first()
        val runnerUp = ranked.getOrNull(1)?.takeIf { it.confidencePercent >= 50 }
        val mobilityText = buildMobilityExplanation(zone, primary.condition.category)

        return TriageEvaluation(
            crop = crop,
            primary = primary,
            runnerUp = runnerUp,
            mobilityExplanation = mobilityText,
        )
    }

    private fun scoreCondition(
        crop: CropSpecies,
        condition: PathologyCondition,
        zone: CanopyZone,
        pattern: SymptomPattern,
        clues: Set<FieldClue>,
    ): PathologyMatch {
        var score = 32
        val reasons = mutableListOf<String>()

        score += zoneDelta(condition, zone, reasons)
        if (pattern in condition.patterns) {
            score += 28
            reasons.add("Pattern aligns with ${condition.name}")
        } else {
            score -= 12
        }

        if (crop.family in condition.susceptibleFamilies) {
            score += 7
            reasons.add("${crop.name} family susceptibility")
        }

        val clueMatches = clues.intersect(condition.confirmingClues)
        if (clueMatches.isNotEmpty()) {
            score += clueMatches.size * 8
            reasons.add("Confirmed by ${clueMatches.size} field clue(s)")
        }

        score += patternSpecificBoost(pattern, condition.id)

        val clamped = score.coerceIn(25, 97)
        val rationale =
            if (reasons.isEmpty()) {
                "Differential baseline for ${crop.name}"
            } else {
                reasons.joinToString(" • ")
            }
        return PathologyMatch(condition = condition, confidencePercent = clamped, rationale = rationale)
    }

    private fun zoneDelta(
        condition: PathologyCondition,
        zone: CanopyZone,
        reasons: MutableList<String>,
    ): Int {
        val isBiotic =
            condition.category == DiagnosisCategory.FUNGAL_OOMYCETE ||
                condition.category == DiagnosisCategory.SAP_PEST
        return when {
            condition.primaryZone == zone -> {
                reasons.add("Matches ${zoneLabel(zone)} canopy zone")
                24
            }
            isBiotic -> 8
            else -> -18
        }
    }

    private fun patternSpecificBoost(
        pattern: SymptomPattern,
        conditionId: String,
    ): Int =
        when {
            pattern == SymptomPattern.BLOSSOM_ROT && conditionId == "calcium_blossom_rot" -> 12
            pattern == SymptomPattern.POWDERY_WHITE && conditionId == "powdery_mildew" -> 15
            pattern == SymptomPattern.CONCENTRIC_RINGS && conditionId == "early_blight" -> 12
            pattern == SymptomPattern.UNDERSIDE_STIPPLE && conditionId == "spider_mites_aphids" -> 15
            else -> 0
        }

    private fun zoneLabel(zone: CanopyZone): String =
        when (zone) {
            CanopyZone.NEW_UPPER -> "new/upper"
            CanopyZone.OLD_LOWER -> "old/lower"
            CanopyZone.STEM_FRUIT_UNDERSIDE -> "stem/fruit/underside"
        }

    private fun buildMobilityExplanation(
        zone: CanopyZone,
        category: DiagnosisCategory,
    ): String =
        when (zone) {
            CanopyZone.OLD_LOWER ->
                if (category == DiagnosisCategory.MOBILE_NUTRIENT) {
                    "Mobile nutrient rule: plants move N, P, K, and Mg upward, so shortages show on older lower leaves."
                } else {
                    "Lower-canopy soil-splash check: rain bounce drives Early Blight spores onto lower foliage first."
                }
            CanopyZone.NEW_UPPER ->
                "Immobile nutrient rule: Ca, Fe, and B cannot relocate, so shortages strike newest tips first."
            CanopyZone.STEM_FRUIT_UNDERSIDE ->
                "Pathogen & vector rule: powdery blooms, greasy lesions, and underside stippling show biotic pressure."
        }
}
