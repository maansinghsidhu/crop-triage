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
        val ranked = CropCatalog.conditions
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

        if (condition.primaryZone == zone) {
            score += 24
            reasons.add("Matches ${zoneLabel(zone)} canopy zone")
        } else if (condition.category == DiagnosisCategory.FUNGAL_OOMYCETE ||
            condition.category == DiagnosisCategory.SAP_PEST
        ) {
            score += 8
        } else {
            score -= 18
        }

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

        if (pattern == SymptomPattern.BLOSSOM_ROT && condition.id == "calcium_blossom_rot") {
            score += 12
        }
        if (pattern == SymptomPattern.POWDERY_WHITE && condition.id == "powdery_mildew") {
            score += 15
        }
        if (pattern == SymptomPattern.CONCENTRIC_RINGS && condition.id == "early_blight") {
            score += 12
        }
        if (pattern == SymptomPattern.UNDERSIDE_STIPPLE && condition.id == "spider_mites_aphids") {
            score += 15
        }

        val clamped = score.coerceIn(25, 97)
        val rationale = if (reasons.isEmpty()) {
            "Differential baseline for ${crop.name}"
        } else {
            reasons.joinToString(" • ")
        }
        return PathologyMatch(
            condition = condition,
            confidencePercent = clamped,
            rationale = rationale,
        )
    }

    private fun zoneLabel(zone: CanopyZone): String = when (zone) {
        CanopyZone.NEW_UPPER -> "new/upper"
        CanopyZone.OLD_LOWER -> "old/lower"
        CanopyZone.STEM_FRUIT_UNDERSIDE -> "stem/fruit/underside"
    }

    private fun buildMobilityExplanation(zone: CanopyZone, category: DiagnosisCategory): String =
        when (zone) {
            CanopyZone.OLD_LOWER -> if (category == DiagnosisCategory.MOBILE_NUTRIENT) {
                "Mobile nutrient rule: plants translocate N, P, K, and Mg upward to protect new shoots, so deficiencies appear on older lower leaves first."
            } else {
                "Lower-canopy soil-splash check: rain bounce drives Early Blight spores onto lower foliage first."
            }
            CanopyZone.NEW_UPPER ->
                "Immobile nutrient rule: Ca, Fe, and B cannot relocate once locked in old tissue, so shortages strike newest tips and blossoms first."
            CanopyZone.STEM_FRUIT_UNDERSIDE ->
                "Pathogen & vector rule: powdery blooms, greasy stem lesions, and underside stippling indicate biotic pressure rather than systemic nutrient lockout."
        }
}
