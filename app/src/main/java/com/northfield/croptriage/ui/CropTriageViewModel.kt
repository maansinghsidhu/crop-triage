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
import com.northfield.croptriage.domain.engine.DilutionRequest
import com.northfield.croptriage.domain.engine.IpmDilutionEngine
import com.northfield.croptriage.domain.engine.SymptomTriageEngine
import com.northfield.croptriage.domain.export.ExportSanitizer
import com.northfield.croptriage.domain.model.AiLesionReport
import com.northfield.croptriage.domain.model.CanopyZone
import com.northfield.croptriage.domain.model.DilutionCalculation
import com.northfield.croptriage.domain.model.FieldClue
import com.northfield.croptriage.domain.model.SymptomPattern
import com.northfield.croptriage.domain.model.TriageEvaluation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class TriageDestination {
    TRIAGE,
    IPM_MIXER,
    MACRO_AI,
    BED_LOG,
    SETTINGS,
}

enum class ExportKind {
    CSV,
    PLAIN_TEXT,
    BACKUP_JSON,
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
    val evaluation: TriageEvaluation =
        SymptomTriageEngine.evaluate(
            "tomato_roma",
            CanopyZone.OLD_LOWER,
            SymptomPattern.INTERVEINAL_CHLOROSIS,
            emptySet(),
        ),
    val selectedInputId: String = "epsom_mgso4",
    val tankVolumeText: String = "2.0",
    val isActiveRate: Boolean = true,
    val plannedSprayHour: Int = 19,
    val dilution: DilutionCalculation =
        IpmDilutionEngine.calculate(
            DilutionRequest(
                input = CropCatalog.findInput("epsom_mgso4"),
                tankVolume = 2.0,
                isMetric = false,
                isActiveRate = true,
                appliedAtMillis = System.currentTimeMillis(),
                plannedSprayHour24 = 19,
            ),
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

class CropTriageViewModel
    @JvmOverloads
    constructor(
        application: Application,
        private val autoConnectBilling: Boolean = true,
    ) : AndroidViewModel(application) {
        private val app = application as CropTriageApp
        private val dao = app.database.dao()
        private val prefsRepo = app.preferencesRepository
        private val billingManager = app.billingManager
        private val cloudRepo = app.cloudSyncRepository
        private val delegate = TriageExportAndCloudDelegate(app, dao, prefsRepo, cloudRepo)
        private val localFlow = MutableStateFlow(TriageUiState())

        val uiState: StateFlow<TriageUiState> =
            combine(
                localFlow,
                prefsRepo.preferencesFlow,
                billingManager.billingState,
                dao.observeBeds(),
                dao.observeTreatments(),
            ) { local, prefs, billing, beds, treatments ->
                val volume = local.tankVolumeText.toDoubleOrNull() ?: 1.0
                val input = CropCatalog.findInput(local.selectedInputId)
                val dilution =
                    IpmDilutionEngine.calculate(
                        DilutionRequest(
                            input = input,
                            tankVolume = volume,
                            isMetric = prefs.isMetricUnits,
                            isActiveRate = local.isActiveRate,
                            appliedAtMillis = System.currentTimeMillis(),
                            plannedSprayHour24 = local.plannedSprayHour,
                        ),
                    )
                local.copy(
                    preferences = prefs,
                    billing = billing,
                    beds = beds,
                    treatments = treatments,
                    dilution = dilution,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localFlow.value)

        private val dispatcher =
            TriageActionDispatcher(
                app = app,
                scope = viewModelScope,
                localFlow = localFlow,
                currentState = { uiState.value },
                delegate = delegate,
            )

        init {
            viewModelScope.launch(Dispatchers.IO) {
                if (dao.getBedsOnce().isEmpty()) {
                    val defaultBed =
                        GardenBedEntity(
                            id = "bed_default_main",
                            name = "Kitchen Bed A",
                            cropId = "tomato_roma",
                            cropName = "Roma Tomato",
                            createdAtMillis = System.currentTimeMillis(),
                        )
                    dao.upsertBed(defaultBed)
                    prefsRepo.setActiveBedId(defaultBed.id)
                }
                val savedPrefs = prefsRepo.preferencesFlow.first()
                val cropId = savedPrefs.selectedCropId
                val restoredEval =
                    SymptomTriageEngine.evaluate(
                        cropId,
                        localFlow.value.selectedZone,
                        localFlow.value.selectedPattern,
                        localFlow.value.selectedClues,
                    )
                localFlow.value =
                    localFlow.value.copy(
                        selectedCropId = cropId,
                        evaluation = restoredEval,
                        selectedInputId = restoredEval.primary.condition.recommendedInputId,
                        cloudStatus = cloudRepo.currentStatus(),
                        diagnoses = dao.getDiagnosesOnce(),
                    )
            }
            if (autoConnectBilling) billingManager.startConnectionAndSync()
        }

        fun dispatch(action: TriageAction) = dispatcher.dispatch(action)

        fun refreshBillingOnResume() = billingManager.refreshOnResume()

        fun buildExport(kind: ExportKind): String =
            when (kind) {
                ExportKind.CSV ->
                    ExportSanitizer.buildTreatmentCsv(
                        uiState.value.bedSnapshots(),
                        uiState.value.treatmentSnapshots(),
                    )
                ExportKind.PLAIN_TEXT ->
                    ExportSanitizer.buildPlainTextSchedule(
                        uiState.value.bedSnapshots(),
                        uiState.value.treatmentSnapshots(),
                    )
                ExportKind.BACKUP_JSON -> {
                    val payload = delegate.buildBackupPayload(uiState.value)
                    ExportSanitizer.encodeBackupJson(payload)
                }
            }
    }
