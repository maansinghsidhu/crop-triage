package com.northfield.croptriage.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.croptriage.CropTriageApp
import com.northfield.croptriage.data.billing.BillingUiState
import com.northfield.croptriage.data.cloud.CloudAuthStatus
import com.northfield.croptriage.data.local.DiagnosisLogEntity
import com.northfield.croptriage.data.local.GardenBedEntity
import com.northfield.croptriage.data.local.TreatmentLogEntity
import com.northfield.croptriage.data.preferences.UserPreferences
import com.northfield.croptriage.domain.engine.CropCatalog
import com.northfield.croptriage.domain.engine.IpmDilutionEngine
import com.northfield.croptriage.domain.engine.SymptomTriageEngine
import com.northfield.croptriage.domain.export.ExportSanitizer
import com.northfield.croptriage.domain.model.AiLesionReport
import com.northfield.croptriage.domain.model.CanopyZone
import com.northfield.croptriage.domain.model.CloudBackupPayload
import com.northfield.croptriage.domain.model.DiagnosisSnapshot
import com.northfield.croptriage.domain.model.DilutionCalculation
import com.northfield.croptriage.domain.model.FieldClue
import com.northfield.croptriage.domain.model.GardenBedSnapshot
import com.northfield.croptriage.domain.model.SymptomPattern
import com.northfield.croptriage.domain.model.TreatmentLogSnapshot
import com.northfield.croptriage.domain.model.TriageEvaluation
import com.northfield.croptriage.platform.CompliancePdfExporter
import com.northfield.croptriage.platform.HarvestSafeWidget
import com.northfield.croptriage.platform.PhiNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class TriageDestination {
    TRIAGE,
    IPM_MIXER,
    MACRO_AI,
    BED_LOG,
    SETTINGS,
}

sealed interface TriageAction {
    data class Navigate(val destination: TriageDestination) : TriageAction
    data class FilterCrops(val query: String) : TriageAction
    data class SelectCrop(val cropId: String) : TriageAction
    data class SelectZone(val zone: CanopyZone) : TriageAction
    data class SelectPattern(val pattern: SymptomPattern) : TriageAction
    data class ToggleClue(val clue: FieldClue) : TriageAction
    data object ResetTree : TriageAction
    data object OpenIpmForDiagnosis : TriageAction
    data class SelectInput(val inputId: String) : TriageAction
    data class UpdateTankVolume(val raw: String) : TriageAction
    data class SetActiveRate(val active: Boolean) : TriageAction
    data class SetSprayHour(val hour: Int) : TriageAction
    data object LogTreatment : TriageAction
    data class AddBed(val name: String, val cropName: String) : TriageAction
    data class SelectBed(val bedId: String) : TriageAction
    data class DeleteTreatment(val logId: String) : TriageAction
    data object ToggleTorch : TriageAction
    data class UpdateZoom(val zoom: Float) : TriageAction
    data class UpdateAiNotes(val notes: String) : TriageAction
    data class RunAiTriage(val bitmap: Bitmap?, val overrideNotes: String? = null) : TriageAction
    data object GenerateCompliancePdf : TriageAction
    data object ClearPdfRef : TriageAction
    data class ImportJson(val rawJson: String) : TriageAction
    data class SetMetricUnits(val enabled: Boolean) : TriageAction
    data class SetDynamicColor(val enabled: Boolean) : TriageAction
    data class SetProPreview(val enabled: Boolean) : TriageAction
    data class ShowPaywall(val visible: Boolean) : TriageAction
    data class PurchasePro(val activity: Activity, val productId: String) : TriageAction
    data object RestorePurchases : TriageAction
    data class SignInGoogle(val activity: Activity) : TriageAction
    data object SignOut : TriageAction
    data object SyncCloud : TriageAction
    data object TestPhiAlert : TriageAction
    data object DismissSnackbar : TriageAction
}

data class TriageUiState(
    val destination: TriageDestination = TriageDestination.TRIAGE,
    val cropQuery: String = "",
    val selectedCropId: String = "tomato_roma",
    val selectedZone: CanopyZone = CanopyZone.OLD_LOWER,
    val selectedPattern: SymptomPattern = SymptomPattern.INTERVEINAL_CHLOROSIS,
    val selectedClues: Set<FieldClue> = emptySet(),
    val evaluation: TriageEvaluation = SymptomTriageEngine.evaluate(
        "tomato_roma",
        CanopyZone.OLD_LOWER,
        SymptomPattern.INTERVEINAL_CHLOROSIS,
        emptySet(),
    ),
    val selectedInputId: String = "epsom_mgso4",
    val tankVolumeText: String = "2.0",
    val isActiveRate: Boolean = true,
    val plannedSprayHour: Int = 19,
    val dilution: DilutionCalculation = IpmDilutionEngine.calculate(
        input = CropCatalog.findInput("epsom_mgso4"),
        tankVolume = 2.0,
        isMetric = false,
        isActiveRate = true,
        appliedAtMillis = System.currentTimeMillis(),
        plannedSprayHour24 = 19,
    ),
    val macroTorchOn: Boolean = false,
    val macroZoomRatio: Float = 1.8f,
    val aiNotes: String = "",
    val aiAnalyzing: Boolean = false,
    val aiReport: AiLesionReport? = null,
    val preferences: UserPreferences = UserPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudStatus: CloudAuthStatus = CloudAuthStatus(),
    val beds: List<GardenBedEntity> = emptyList(),
    val treatments: List<TreatmentLogEntity> = emptyList(),
    val diagnoses: List<DiagnosisLogEntity> = emptyList(),
    val showPaywall: Boolean = false,
    val snackbarMessage: String? = null,
    val exportedPdfFile: File? = null,
)

class CropTriageViewModel @JvmOverloads constructor(
    application: Application,
    private val autoConnectBilling: Boolean = true,
) : AndroidViewModel(application) {

    private val app = application as CropTriageApp
    private val dao = app.database.dao()
    private val prefsRepo = app.preferencesRepository
    private val billingManager = app.billingManager
    private val aiService = app.aiService
    private val cloudRepo = app.cloudSyncRepository

    private val localFlow = MutableStateFlow(TriageUiState())

    val uiState: StateFlow<TriageUiState> = combine(
        localFlow,
        prefsRepo.preferencesFlow,
        billingManager.billingState,
        dao.observeBeds(),
        dao.observeTreatments(),
    ) { local, prefs, billing, beds, treatments ->
        val volume = local.tankVolumeText.toDoubleOrNull() ?: 1.0
        val input = CropCatalog.findInput(local.selectedInputId)
        val dilution = IpmDilutionEngine.calculate(
            input = input,
            tankVolume = volume,
            isMetric = prefs.isMetricUnits,
            isActiveRate = local.isActiveRate,
            appliedAtMillis = System.currentTimeMillis(),
            plannedSprayHour24 = local.plannedSprayHour,
        )
        local.copy(
            preferences = prefs,
            billing = billing,
            beds = beds,
            treatments = treatments,
            dilution = dilution,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = localFlow.value,
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            seedDefaultBedIfEmpty()
            localFlow.value = localFlow.value.copy(
                cloudStatus = cloudRepo.currentStatus(),
                diagnoses = dao.getDiagnosesOnce(),
            )
        }
        if (autoConnectBilling) {
            billingManager.startConnectionAndSync()
        }
    }

    fun dispatch(action: TriageAction) {
        when (action) {
            is TriageAction.Navigate -> localFlow.value = localFlow.value.copy(destination = action.destination)
            is TriageAction.FilterCrops -> localFlow.value = localFlow.value.copy(cropQuery = action.query)
            is TriageAction.SelectCrop -> {
                viewModelScope.launch { prefsRepo.setSelectedCropId(action.cropId) }
                recomputeTriage(cropId = action.cropId)
            }
            is TriageAction.SelectZone -> recomputeTriage(zone = action.zone)
            is TriageAction.SelectPattern -> recomputeTriage(pattern = action.pattern)
            is TriageAction.ToggleClue -> {
                val cur = localFlow.value.selectedClues
                recomputeTriage(clues = if (action.clue in cur) cur - action.clue else cur + action.clue)
            }
            TriageAction.ResetTree -> recomputeTriage(
                zone = CanopyZone.OLD_LOWER,
                pattern = SymptomPattern.INTERVEINAL_CHLOROSIS,
                clues = emptySet(),
            )
            TriageAction.OpenIpmForDiagnosis -> {
                val rec = localFlow.value.evaluation.primary.condition.recommendedInputId
                localFlow.value = localFlow.value.copy(
                    selectedInputId = rec,
                    destination = TriageDestination.IPM_MIXER,
                )
            }
            is TriageAction.SelectInput -> localFlow.value = localFlow.value.copy(selectedInputId = action.inputId)
            is TriageAction.UpdateTankVolume -> localFlow.value = localFlow.value.copy(tankVolumeText = action.raw)
            is TriageAction.SetActiveRate -> localFlow.value = localFlow.value.copy(isActiveRate = action.active)
            is TriageAction.SetSprayHour ->
                localFlow.value = localFlow.value.copy(plannedSprayHour = action.hour.coerceIn(0, 23))
            TriageAction.LogTreatment -> logCurrentTreatment()
            is TriageAction.AddBed -> addGardenBed(action.name, action.cropName)
            is TriageAction.SelectBed -> viewModelScope.launch { prefsRepo.setActiveBedId(action.bedId) }
            is TriageAction.DeleteTreatment -> deleteTreatment(action.logId)
            TriageAction.ToggleTorch ->
                localFlow.value = localFlow.value.copy(macroTorchOn = !localFlow.value.macroTorchOn)
            is TriageAction.UpdateZoom ->
                localFlow.value = localFlow.value.copy(macroZoomRatio = action.zoom.coerceIn(1f, 4f))
            is TriageAction.UpdateAiNotes -> localFlow.value = localFlow.value.copy(aiNotes = action.notes)
            is TriageAction.RunAiTriage -> runAiPhotoTriage(action.bitmap, action.overrideNotes)
            TriageAction.GenerateCompliancePdf -> generateCompliancePdf()
            TriageAction.ClearPdfRef -> localFlow.value = localFlow.value.copy(exportedPdfFile = null)
            is TriageAction.ImportJson -> importBackupJson(action.rawJson)
            is TriageAction.SetMetricUnits -> viewModelScope.launch { prefsRepo.setMetricUnits(action.enabled) }
            is TriageAction.SetDynamicColor -> viewModelScope.launch { prefsRepo.setDynamicColor(action.enabled) }
            is TriageAction.SetProPreview -> viewModelScope.launch { prefsRepo.setProPreviewEnabled(action.enabled) }
            is TriageAction.ShowPaywall -> localFlow.value = localFlow.value.copy(showPaywall = action.visible)
            is TriageAction.PurchasePro -> billingManager.launchPurchase(action.activity, action.productId)
            TriageAction.RestorePurchases -> billingManager.restorePurchases()
            is TriageAction.SignInGoogle -> signInWithGoogle(action.activity)
            TriageAction.SignOut -> signOut()
            TriageAction.SyncCloud -> syncToCloud()
            TriageAction.TestPhiAlert -> triggerTestPhiNotification()
            TriageAction.DismissSnackbar -> localFlow.value = localFlow.value.copy(snackbarMessage = null)
        }
    }

    fun refreshBillingOnResume() = billingManager.refreshOnResume()

    fun buildCsvExport(): String {
        val current = uiState.value
        return ExportSanitizer.buildTreatmentCsv(current.bedSnapshots(), current.treatmentSnapshots())
    }

    fun buildPlainTextExport(): String {
        val current = uiState.value
        return ExportSanitizer.buildPlainTextSchedule(current.bedSnapshots(), current.treatmentSnapshots())
    }

    fun buildBackupJson(): String = ExportSanitizer.encodeBackupJson(uiState.value.toCloudBackupPayload())

    private suspend fun seedDefaultBedIfEmpty() {
        if (dao.getBedsOnce().isEmpty()) {
            val defaultBed = GardenBedEntity(
                id = "bed_default_main",
                name = "Kitchen Bed A",
                cropId = "tomato_roma",
                cropName = "Roma Tomato",
                createdAtMillis = System.currentTimeMillis(),
            )
            dao.upsertBed(defaultBed)
            prefsRepo.setActiveBedId(defaultBed.id)
        }
    }

    private fun recomputeTriage(
        cropId: String = localFlow.value.selectedCropId,
        zone: CanopyZone = localFlow.value.selectedZone,
        pattern: SymptomPattern = localFlow.value.selectedPattern,
        clues: Set<FieldClue> = localFlow.value.selectedClues,
    ) {
        val eval = SymptomTriageEngine.evaluate(cropId, zone, pattern, clues)
        localFlow.value = localFlow.value.copy(
            selectedCropId = cropId,
            selectedZone = zone,
            selectedPattern = pattern,
            selectedClues = clues,
            evaluation = eval,
            selectedInputId = eval.primary.condition.recommendedInputId,
        )
    }

    private fun logCurrentTreatment() {
        val current = uiState.value
        val activeBed = current.beds.firstOrNull { it.id == current.preferences.activeBedId }
            ?: current.beds.firstOrNull()
        val bedId = activeBed?.id ?: "bed_default_main"
        val bedName = activeBed?.name ?: "Kitchen Bed A"
        val now = System.currentTimeMillis()
        val calc = current.dilution
        val logId = "trt_${UUID.randomUUID()}"

        viewModelScope.launch(Dispatchers.IO) {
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
                context = app,
                logId = logId,
                cropName = current.evaluation.crop.name,
                bedName = bedName,
                phiDays = calc.phiDays,
                safeHarvestMillis = calc.safeHarvestEpochMillis,
            )
            HarvestSafeWidget.refreshAll(app)
            localFlow.value = localFlow.value.copy(
                diagnoses = dao.getDiagnosesOnce(),
                snackbarMessage = "Logged ${calc.input.name} (${calc.phiDays}d PHI) to $bedName",
            )
        }
    }

    private fun addGardenBed(name: String, cropName: String) {
        val current = uiState.value
        if (!current.preferences.isProEffective && current.beds.size >= 1) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        val cleanName = name.trim().ifBlank { "Bed ${current.beds.size + 1}" }
        val cleanCrop = cropName.trim().ifBlank { current.evaluation.crop.name }
        val newId = "bed_${UUID.randomUUID()}"
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertBed(
                GardenBedEntity(
                    id = newId,
                    name = cleanName,
                    cropId = current.selectedCropId,
                    cropName = cleanCrop,
                    createdAtMillis = System.currentTimeMillis(),
                ),
            )
            prefsRepo.setActiveBedId(newId)
            localFlow.value = localFlow.value.copy(snackbarMessage = "Added $cleanName")
        }
    }

    private fun deleteTreatment(logId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteTreatment(logId)
            HarvestSafeWidget.refreshAll(app)
            localFlow.value = localFlow.value.copy(snackbarMessage = "Treatment removed")
        }
    }

    private fun runAiPhotoTriage(bitmap: Bitmap?, overrideNotes: String?) {
        val current = uiState.value
        if (!current.preferences.isProEffective) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        val noteToUse = overrideNotes ?: current.aiNotes
        localFlow.value = localFlow.value.copy(aiAnalyzing = true, aiNotes = noteToUse)
        viewModelScope.launch {
            val report = aiService.analyzeLeafLesion(
                cropName = current.evaluation.crop.name,
                userNotes = noteToUse,
                bitmap = bitmap,
            )
            localFlow.value = localFlow.value.copy(aiAnalyzing = false, aiReport = report)
        }
    }

    private fun generateCompliancePdf() {
        val current = uiState.value
        if (!current.preferences.isProEffective) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        viewModelScope.launch {
            CompliancePdfExporter.exportCompliancePdf(
                context = app,
                beds = current.bedSnapshots(),
                logs = current.treatmentSnapshots(),
            ).onSuccess { file ->
                localFlow.value = localFlow.value.copy(
                    exportedPdfFile = file,
                    snackbarMessage = "Compliance PDF ready: ${file.name}",
                )
            }.onFailure { err ->
                localFlow.value = localFlow.value.copy(snackbarMessage = err.message ?: "PDF export failed")
            }
        }
    }

    private fun importBackupJson(rawJson: String) {
        ExportSanitizer.decodeBackupJsonValidated(rawJson).onSuccess { payload ->
            viewModelScope.launch(Dispatchers.IO) {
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
                localFlow.value = localFlow.value.copy(
                    snackbarMessage = "Restored ${payload.beds.size} beds & ${payload.treatments.size} logs",
                )
            }
        }.onFailure { err ->
            localFlow.value = localFlow.value.copy(snackbarMessage = err.message ?: "Invalid backup JSON")
        }
    }

    private fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudRepo.signInWithGoogle(activity).onSuccess { status ->
                localFlow.value = localFlow.value.copy(
                    cloudStatus = status,
                    snackbarMessage = "Signed in as ${status.email}",
                )
            }.onFailure { err ->
                localFlow.value = localFlow.value.copy(
                    snackbarMessage = err.message ?: "Google Sign-In unavailable",
                )
            }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            val status = cloudRepo.signOut()
            localFlow.value = localFlow.value.copy(
                cloudStatus = status,
                snackbarMessage = "Signed out of cloud sync",
            )
        }
    }

    private fun syncToCloud() {
        val current = uiState.value
        if (!current.preferences.isProEffective) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        viewModelScope.launch {
            cloudRepo.pushBackup(current.toCloudBackupPayload()).onSuccess { summary ->
                localFlow.value = localFlow.value.copy(
                    cloudStatus = current.cloudStatus.copy(lastSyncSummary = summary),
                    snackbarMessage = summary,
                )
            }.onFailure { err ->
                localFlow.value = localFlow.value.copy(snackbarMessage = err.message ?: "Cloud sync failed")
            }
        }
    }

    private fun triggerTestPhiNotification() {
        val current = uiState.value
        val posted = PhiNotificationHelper.postPhiAlert(
            context = app,
            cropName = current.evaluation.crop.name,
            bedName = current.beds.firstOrNull()?.name ?: "Kitchen Bed A",
            phiDays = current.dilution.phiDays,
            safeHarvestMillis = current.dilution.safeHarvestEpochMillis,
        )
        localFlow.value = localFlow.value.copy(
            snackbarMessage = if (posted) {
                "PHI harvest clearance alert sent"
            } else {
                "Enable Notifications permission to preview PHI alerts"
            },
        )
    }

    private fun TriageUiState.bedSnapshots(): List<GardenBedSnapshot> =
        beds.map { GardenBedSnapshot(it.id, it.name, it.cropName, it.createdAtMillis) }

    private fun TriageUiState.treatmentSnapshots(): List<TreatmentLogSnapshot> =
        treatments.map {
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

    private fun TriageUiState.toCloudBackupPayload(): CloudBackupPayload = CloudBackupPayload(
        exportedAtMillis = System.currentTimeMillis(),
        beds = bedSnapshots(),
        treatments = treatmentSnapshots(),
        diagnoses = diagnoses.map {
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
}
