package com.northfield.croptriage

import com.northfield.croptriage.domain.engine.CropCatalog
import com.northfield.croptriage.domain.engine.DilutionRequest
import com.northfield.croptriage.domain.engine.IpmDilutionEngine
import com.northfield.croptriage.domain.export.ExportSanitizer
import com.northfield.croptriage.domain.model.CloudBackupPayload
import com.northfield.croptriage.domain.model.GardenBedSnapshot
import com.northfield.croptriage.domain.model.TreatmentLogSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IpmDilutionAndExportTest {
    @Test
    fun calculatesUsAndMetricDilutionAndPollinatorSafety() {
        val spinosad = CropCatalog.findInput("spinosad")
        val now = 1_700_000_000_000L

        val daytimeCalc =
            IpmDilutionEngine.calculate(
                DilutionRequest(
                    input = spinosad,
                    tankVolume = 2.0,
                    isMetric = false,
                    isActiveRate = true,
                    appliedAtMillis = now,
                    plannedSprayHour24 = 12,
                ),
            )
        assertTrue(daytimeCalc.pollinatorWarning)
        assertEquals(3, daytimeCalc.phiDays)
        assertTrue(daytimeCalc.dosePrimaryDisplay.contains("tbsp"))

        val duskMetricCalc =
            IpmDilutionEngine.calculate(
                DilutionRequest(
                    input = spinosad,
                    tankVolume = 5.0,
                    isMetric = true,
                    isActiveRate = false,
                    appliedAtMillis = now,
                    plannedSprayHour24 = 20,
                ),
            )
        assertFalse(duskMetricCalc.pollinatorWarning)
        assertEquals("13.0 mL", duskMetricCalc.doseMetricDisplay)
    }

    @Test
    fun clampsInvalidTankVolumesAndComputesPhiDays() {
        val neem = CropCatalog.findInput("neem_70")
        val nanCalc = IpmDilutionEngine.calculate(DilutionRequest(neem, Double.NaN, false, false, 1000L, 19))
        assertEquals(1.0, nanCalc.tankVolume, 0.001)

        val negCalc = IpmDilutionEngine.calculate(DilutionRequest(neem, -4.0, false, false, 1000L, 19))
        assertEquals(0.1, negCalc.tankVolume, 0.001)

        assertEquals(0, IpmDilutionEngine.remainingPhiDays(1000L, 2000L))
        assertEquals(2, IpmDilutionEngine.remainingPhiDays(172_800_000L, 1L))
    }

    @Test
    fun neutralizesCsvFormulaInjectionAndBoundsImportSize() {
        assertEquals("\"'=CMD|'/C calc'!A0\"", ExportSanitizer.sanitizeCsvCell("=CMD|'/C calc'!A0"))
        assertEquals("\"'+1+2\"", ExportSanitizer.sanitizeCsvCell("+1+2"))
        assertEquals("\"' -2+3\"", ExportSanitizer.sanitizeCsvCell(" -2+3"))
        assertEquals("\"'@SUM(A1:A2)\"", ExportSanitizer.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"Roma \"\"Red\"\"\"", ExportSanitizer.sanitizeCsvCell("Roma \"Red\""))

        val oversized = "a".repeat(ExportSanitizer.MAX_IMPORT_BYTES + 10)
        assertTrue(ExportSanitizer.decodeBackupJsonValidated(oversized).isFailure)

        val payload =
            CloudBackupPayload(
                exportedAtMillis = 12345L,
                beds = listOf(GardenBedSnapshot("b1", "Bed 1", "Tomato", 12345L)),
                treatments =
                    listOf(
                        TreatmentLogSnapshot("t1", "b1", "Bed 1", "Tomato", "Blight", "Copper", "2 tsp", 1, 100L, 200L),
                    ),
                diagnoses = emptyList(),
            )
        val encoded = ExportSanitizer.encodeBackupJson(payload)
        val decoded = ExportSanitizer.decodeBackupJsonValidated(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().beds.size)
    }
}
