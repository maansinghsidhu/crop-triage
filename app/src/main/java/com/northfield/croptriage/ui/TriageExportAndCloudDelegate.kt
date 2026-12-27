package com.northfield.croptriage.ui

import android.app.Activity
import android.content.Context
import com.northfield.croptriage.data.cloud.CloudAuthStatus
import com.northfield.croptriage.data.cloud.CropCloudSyncRepository
import com.northfield.croptriage.data.local.CropTriageDao
import com.northfield.croptriage.data.local.DiagnosisLogEntity
import com.northfield.croptriage.data.local.GardenBedEntity
import com.northfield.croptriage.data.local.TreatmentLogEntity
import com.northfield.croptriage.data.preferences.UserPreferencesRepository
import com.northfield.croptriage.domain.export.ExportSanitizer
import com.northfield.croptriage.domain.model.CloudBackupPayload
import com.northfield.croptriage.domain.model.DiagnosisSnapshot
import com.northfield.croptriage.domain.model.GardenBedSnapshot
import com.northfield.croptriage.domain.model.TreatmentLogSnapshot
import com.northfield.croptriage.platform.CompliancePdfExporter
import com.northfield.croptriage.platform.HarvestSafeWidget
import com.northfield.croptriage.platform.PhiNotificationHelper
import com.northfield.croptriage.platform.PhiReminderRequest
import java.io.File
import java.util.UUID

internal class TriageExportAndCloudDelegate(
    private val context: Context,
    private val dao: CropTriageDao,
    private val prefsRepo: UserPreferencesRepository,
    private val cloudRepo: CropCloudSyncRepository,
) {

internal class TriageExportAndCloudDelegate(
    private val context: Context,
    private val dao: CropTriageDao,
    private val cloudRepo: CropCloudSyncRepository,
) {
    fun bedSnapshots(state: TriageUiState): List<GardenBedSnapshot> =
        state.beds.map { GardenBedSnapshot(it.id, it.name, it.cropName, it.createdAtMillis) }

    fun treatmentSnapshots(state: TriageUiState): List<TreatmentLogSnapshot> =
        state.treatments.map {
            TreatmentLogSnapshot(
                it.id,
                it.bedId,
                it.bedName,
                it.cropName,
                it.conditionName,
                it.inputName,
                it.doseSummary,
                it.phiDays,
                it.appliedAtMillis,
                it.safeHarvestMillis,
            )
        }

    fun buildBackupPayload(state: TriageUiState): CloudBackupPayload = CloudBackupPayload(
        exportedAtMillis = System.currentTimeMillis(),
        beds = bedSnapshots(state),
        treatments = treatmentSnapshots(state),
        diagnoses = state.diagnoses.map {
            DiagnosisSnapshot(
                it.id,
                it.cropId,
                it.cropName,
                it.conditionId,
                it.conditionName,
                it.category,
                it.confidencePercent,
                it.createdAtMillis,
            )
        },
    )

    suspend fun generatePdf(state: TriageUiState): Result<File> =
        CompliancePdfExporter.exportCompliancePdf(context, bedSnapshots(state), treatmentSnapshots(state))

    suspend fun importJson(rawJson: String): Result<String> {
        val parsed = ExportSanitizer.decodeBackupJsonValidated(rawJson)
        return parsed.mapCatching { payload ->
            payload.beds.forEach {
                dao.upsertBed(GardenBedEntity(it.id, it.name, "tomato_roma", it.cropName, it.createdAtMillis))
            }
            payload.treatments.forEach {
                dao.upsertTreatment(
                    TreatmentLogEntity(
                        it.id,
                        it.bedId,
                        it.bedName,
                        it.cropName,
                        it.conditionName,
                        "IMPORTED",
                        "custom",
                        it.inputName,
                        it.doseSummary,
                        it.phiDays,
                        it.appliedAtMillis,
                        it.safeHarvestMillis,
                    ),
                )
            }
            "Restored ${payload.beds.size} beds & ${payload.treatments.size} logs"
        }
    }

    suspend fun signIn(activity: Activity): Result<CloudAuthStatus> = cloudRepo.signInWithGoogle(activity)

    suspend fun signOut(): CloudAuthStatus = cloudRepo.signOut()

    suspend fun syncBackup(state: TriageUiState): Result<String> =
        cloudRepo.pushBackup(buildBackupPayload(state))

    fun postTestPhiAlert(state: TriageUiState): String {
        val posted = PhiNotificationHelper.postPhiAlert(
            context = context,
            cropName = state.evaluation.crop.name,
            bedName = state.beds.firstOrNull()?.name ?: "Kitchen Bed A",
            phiDays = state.dilution.phiDays,
            safeHarvestMillis = state.dilution.safeHarvestEpochMillis,
        )
        return if (posted) {
            "PHI harvest clearance alert sent"
        } else {
            "Enable Notifications permission to preview PHI alerts"
        }
    }

    suspend fun logTreatment(current: TriageUiState): Pair<List<DiagnosisLogEntity>, String> {
        val activeBed = current.beds.firstOrNull { it.id == current.preferences.activeBedId }
            ?: current.beds.firstOrNull()
        val bedId = activeBed?.id ?: "bed_default_main"
        val bedName = activeBed?.name ?: "Kitchen Bed A"
        val now = System.currentTimeMillis()
        val calc = current.dilution
        val logId = "trt_${UUID.randomUUID()}"

        if (activeBed == null) {
            dao.upsertBed(
                GardenBedEntity(
                    id = bedId,
                    name = bedName,
                    cropId = current.evaluation.crop.id,
                    cropName = current.evaluation.crop.name,
                    createdAtMillis = now,
                ),
            )
        }
        val doseSummary = if (calc.isMetric) calc.doseMetricDisplay else calc.dosePrimaryDisplay
        dao.upsertTreatment(
            TreatmentLogEntity(
                id = logId,
                bedId = bedId,
                bedName = bedName,
                cropName = current.evaluation.crop.name,
                conditionName = current.evaluation.primary.condition.name,
                category = current.evaluation.primary.condition.category.name,
                inputId = calc.input.id,
                inputName = calc.input.name,
                doseSummary = doseSummary,
                phiDays = calc.phiDays,
                appliedAtMillis = now,
                safeHarvestMillis = calc.safeHarvestEpochMillis,
            ),
        )
        dao.upsertDiagnosis(
            DiagnosisLogEntity(
                id = "diag_${UUID.randomUUID()}",
                cropId = current.evaluation.crop.id,
                cropName = current.evaluation.crop.name,
                conditionId = current.evaluation.primary.condition.id,
                conditionName = current.evaluation.primary.condition.name,
                category = current.evaluation.primary.condition.category.name,
                confidencePercent = current.evaluation.primary.confidencePercent,
                notes = current.evaluation.primary.rationale,
                createdAtMillis = now,
            ),
        )
        PhiNotificationHelper.scheduleHarvestClearanceReminder(
            context,
            PhiReminderRequest(
                logId,
                current.evaluation.crop.name,
                bedName,
                calc.phiDays,
                calc.safeHarvestEpochMillis,
            ),
        )
        HarvestSafeWidget.refreshAll(context)
        return dao.getDiagnosesOnce() to "Logged ${calc.input.name} (${calc.phiDays}d PHI) to $bedName"
    }

    suspend fun addBed(current: TriageUiState, name: String, cropName: String): String {
        val cleanName = name.trim().ifBlank { "Bed ${current.beds.size + 1}" }
        val cleanCrop = cropName.trim().ifBlank { current.evaluation.crop.name }
        val newId = "bed_${UUID.randomUUID()}"
        dao.upsertBed(
            GardenBedEntity(newId, cleanName, current.selectedCropId, cleanCrop, System.currentTimeMillis()),
        )
        prefsRepo.setActiveBedId(newId)
        return "Added $cleanName"
    }
}
