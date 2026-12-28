package com.northfield.croptriage

import com.northfield.croptriage.domain.engine.CropCatalog
import com.northfield.croptriage.domain.engine.SymptomTriageEngine
import com.northfield.croptriage.domain.model.CanopyZone
import com.northfield.croptriage.domain.model.DiagnosisCategory
import com.northfield.croptriage.domain.model.FieldClue
import com.northfield.croptriage.domain.model.SymptomPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SymptomTriageEngineTest {
    @Test
    fun catalogHasOver40EdibleCropsAndValidInputs() {
        assertTrue(CropCatalog.crops.size >= 40)
        assertTrue(CropCatalog.organicInputs.size >= 10)
        CropCatalog.conditions.forEach { condition ->
            val input = CropCatalog.findInput(condition.recommendedInputId)
            assertEquals(condition.recommendedInputId, input.id)
        }
    }

    @Test
    fun separatesMobileMagnesiumFromImmobileIronByCanopyZone() {
        val oldLeafResult =
            SymptomTriageEngine.evaluate(
                cropId = "tomato_roma",
                zone = CanopyZone.OLD_LOWER,
                pattern = SymptomPattern.INTERVEINAL_CHLOROSIS,
                clues = setOf(FieldClue.WET_SOIL),
            )
        assertEquals("magnesium_deficiency", oldLeafResult.primary.condition.id)
        assertEquals(DiagnosisCategory.MOBILE_NUTRIENT, oldLeafResult.primary.condition.category)

        val newLeafResult =
            SymptomTriageEngine.evaluate(
                cropId = "blueberry",
                zone = CanopyZone.NEW_UPPER,
                pattern = SymptomPattern.INTERVEINAL_CHLOROSIS,
                clues = setOf(FieldClue.ALKALINE_SOIL),
            )
        assertEquals("iron_chlorosis", newLeafResult.primary.condition.id)
        assertEquals(DiagnosisCategory.IMMOBILE_NUTRIENT, newLeafResult.primary.condition.category)
    }

    @Test
    fun blossomEndRotAndFungalLesionsClassifyDeterministically() {
        val blossomRot =
            SymptomTriageEngine.evaluate(
                cropId = "tomato_beef",
                zone = CanopyZone.NEW_UPPER,
                pattern = SymptomPattern.BLOSSOM_ROT,
                clues = setOf(FieldClue.HEAT_DROUGHT),
            )
        assertEquals("calcium_blossom_rot", blossomRot.primary.condition.id)

        val earlyBlight =
            SymptomTriageEngine.evaluate(
                cropId = "tomato_roma",
                zone = CanopyZone.OLD_LOWER,
                pattern = SymptomPattern.CONCENTRIC_RINGS,
                clues = setOf(FieldClue.WET_SOIL),
            )
        assertEquals("early_blight", earlyBlight.primary.condition.id)

        val powdery =
            SymptomTriageEngine.evaluate(
                cropId = "zucchini",
                zone = CanopyZone.STEM_FRUIT_UNDERSIDE,
                pattern = SymptomPattern.POWDERY_WHITE,
                clues = setOf(FieldClue.HEAT_DROUGHT),
            )
        assertEquals("powdery_mildew", powdery.primary.condition.id)
    }
}
