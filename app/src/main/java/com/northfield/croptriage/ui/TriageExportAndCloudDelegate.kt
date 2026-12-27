package com.northfield.croptriage.ui

import android.app.Activity
import android.content.Context
import com.northfield.croptriage.data.cloud.CloudAuthStatus
import com.northfield.croptriage.data.cloud.CropCloudSyncRepository
import com.northfield.croptriage.data.local.CropTriageDao
import com.northfield.croptriage.data.local.GardenBedEntity
import com.northfield.croptriage.data.local.TreatmentLogEntity
import com.northfield.croptriage.domain.export.ExportSanitizer
import com.northfield.croptriage.domain.model.CloudBackupPayload
import com.northfield.croptriage.domain.model.DiagnosisSnapshot
import com.northfield.croptriage.domain.model.GardenBedSnapshot
import com.northfield.croptriage.domain.model.TreatmentLogSnapshot
import com.northfield.croptriage.platform.CompliancePdfExporter
import com.northfield.croptriage.platform.PhiNotificationHelper
import java.io.File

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
}
