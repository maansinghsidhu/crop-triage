package com.northfield.croptriage.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class CanopyZone {
    NEW_UPPER,
    OLD_LOWER,
    STEM_FRUIT_UNDERSIDE,
}

@Serializable
enum class SymptomPattern {
    UNIFORM_YELLOW,
    INTERVEINAL_CHLOROSIS,
    PURPLE_VEINS,
    SCORCHED_MARGINS,
    BLOSSOM_ROT,
    CONCENTRIC_RINGS,
    POWDERY_WHITE,
    UNDERSIDE_STIPPLE,
}

@Serializable
enum class FieldClue {
    WET_SOIL,
    ALKALINE_SOIL,
    UNDERSIDE_MITES,
    HEAT_DROUGHT,
}

@Serializable
enum class DiagnosisCategory {
    MOBILE_NUTRIENT,
    IMMOBILE_NUTRIENT,
    FUNGAL_OOMYCETE,
    SAP_PEST,
}

@Serializable
enum class CropFamily {
    SOLANACEAE,
    CUCURBITACEAE,
    BRASSICACEAE,
    LEAFY_GREENS,
    ALLIUM,
    POME_STONE_FRUIT,
    BERRY,
    CITRUS,
    ROOT_TUBER,
    LEGUME,
}

@Serializable
data class CropSpecies(
    val id: String,
    val name: String,
    val botanicalName: String,
    val family: CropFamily,
    val optimalPhMin: Double,
    val optimalPhMax: Double,
)

@Serializable
data class PathologyCondition(
    val id: String,
    val name: String,
    val category: DiagnosisCategory,
    val primaryZone: CanopyZone,
    val patterns: Set<SymptomPattern>,
    val confirmingClues: Set<FieldClue>,
    val lookAlikeWarning: String,
    val organicAction: String,
    val recommendedInputId: String,
    val susceptibleFamilies: Set<CropFamily>,
)

@Serializable
data class PathologyMatch(
    val condition: PathologyCondition,
    val confidencePercent: Int,
    val rationale: String,
)

@Serializable
data class TriageEvaluation(
    val crop: CropSpecies,
    val primary: PathologyMatch,
    val runnerUp: PathologyMatch?,
    val mobilityExplanation: String,
)

@Serializable
data class OrganicInput(
    val id: String,
    val name: String,
    val activeIngredient: String,
    val omriListed: Boolean,
    val preventiveRateTspPerGal: Double,
    val activeRateTspPerGal: Double,
    val mlPerLiterPreventive: Double,
    val mlPerLiterActive: Double,
    val phiDays: Int,
    val beeToxicityHigh: Boolean,
    val surfactantMixNote: String,
    val targetPests: String,
)

@Serializable
data class DilutionCalculation(
    val input: OrganicInput,
    val tankVolume: Double,
    val isMetric: Boolean,
    val isActiveRate: Boolean,
    val dosePrimaryDisplay: String,
    val doseMetricDisplay: String,
    val phiDays: Int,
    val safeHarvestEpochMillis: Long,
    val pollinatorWarning: Boolean,
    val mixInstructions: String,
)

@Serializable
data class AiLesionReport(
    val conditionName: String,
    val category: String,
    val confidencePercent: Int,
    val reasoning: String,
    val omriTreatment: String,
    val phiDays: Int,
    val phiWarning: String,
    val isOfflineFallback: Boolean = false,
)

@Serializable
data class GardenBedSnapshot(
    val id: String,
    val name: String,
    val cropName: String,
    val createdAtMillis: Long,
)

@Serializable
data class TreatmentLogSnapshot(
    val id: String,
    val bedId: String,
    val bedName: String,
    val cropName: String,
    val conditionName: String,
    val inputName: String,
    val doseSummary: String,
    val phiDays: Int,
    val appliedAtMillis: Long,
    val safeHarvestMillis: Long,
)

@Serializable
data class DiagnosisSnapshot(
    val id: String,
    val cropId: String,
    val cropName: String,
    val conditionId: String,
    val conditionName: String,
    val category: String,
    val confidencePercent: Int,
    val createdAtMillis: Long,
)

@Serializable
data class CloudBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val beds: List<GardenBedSnapshot>,
    val treatments: List<TreatmentLogSnapshot>,
    val diagnoses: List<DiagnosisSnapshot>,
)
