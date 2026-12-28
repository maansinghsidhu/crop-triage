package com.northfield.croptriage.ui

import android.graphics.Bitmap
import com.northfield.croptriage.CropTriageApp
import com.northfield.croptriage.domain.engine.SymptomTriageEngine
import com.northfield.croptriage.domain.model.CanopyZone
import com.northfield.croptriage.domain.model.FieldClue
import com.northfield.croptriage.domain.model.SymptomPattern
import com.northfield.croptriage.platform.HarvestSafeWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal class TriageActionDispatcher(
    private val app: CropTriageApp,
    private val scope: CoroutineScope,
    private val localFlow: MutableStateFlow<TriageUiState>,
    private val currentState: () -> TriageUiState,
    private val delegate: TriageExportAndCloudDelegate,
) {
    private val dao = app.database.dao()
    private val prefsRepo = app.preferencesRepository
    private val billingManager = app.billingManager
    private val aiService = app.aiService

    fun dispatch(action: TriageAction) {
        when (action) {
            is TriageAction.Navigate,
            is TriageAction.FilterCrops,
            is TriageAction.SelectCrop,
            is TriageAction.SelectZone,
            is TriageAction.SelectPattern,
            is TriageAction.ToggleClue,
            TriageAction.ResetTree,
            TriageAction.OpenIpmForDiagnosis,
            -> handleTriageNavigation(action)

            is TriageAction.SelectInput,
            is TriageAction.UpdateTankVolume,
            is TriageAction.SetActiveRate,
            is TriageAction.SetSprayHour,
            TriageAction.LogTreatment,
            is TriageAction.AddBed,
            is TriageAction.SelectBed,
            is TriageAction.DeleteTreatment,
            -> handleIpmAndBeds(action)

            is TriageAction.ToggleTorch,
            is TriageAction.UpdateZoom,
            is TriageAction.UpdateAiNotes,
            is TriageAction.RunAiTriage,
            TriageAction.GenerateCompliancePdf,
            TriageAction.ClearPdfRef,
            is TriageAction.ImportJson,
            -> handleMacroAndExports(action)

            else -> handleBillingAndPrefs(action)
        }
    }

    private fun handleTriageNavigation(action: TriageAction) {
        when (action) {
            is TriageAction.Navigate -> {
                localFlow.value = localFlow.value.copy(destination = action.destination)
            }
            is TriageAction.FilterCrops -> {
                localFlow.value = localFlow.value.copy(cropQuery = action.query)
            }
            is TriageAction.SelectCrop -> {
                scope.launch { prefsRepo.setSelectedCropId(action.cropId) }
                recomputeTriage(cropId = action.cropId)
            }
            is TriageAction.SelectZone -> recomputeTriage(zone = action.zone)
            is TriageAction.SelectPattern -> recomputeTriage(pattern = action.pattern)
            is TriageAction.ToggleClue -> {
                val cur = localFlow.value.selectedClues
                val next = if (action.clue in cur) cur - action.clue else cur + action.clue
                recomputeTriage(clues = next)
            }
            TriageAction.ResetTree ->
                recomputeTriage(
                    zone = CanopyZone.OLD_LOWER,
                    pattern = SymptomPattern.INTERVEINAL_CHLOROSIS,
                    clues = emptySet(),
                )
            TriageAction.OpenIpmForDiagnosis -> {
                val rec = localFlow.value.evaluation.primary.condition.recommendedInputId
                localFlow.value =
                    localFlow.value.copy(
                        selectedInputId = rec,
                        destination = TriageDestination.IPM_MIXER,
                    )
            }
            else -> Unit
        }
    }

    private fun handleIpmAndBeds(action: TriageAction) {
        when (action) {
            is TriageAction.SelectInput -> {
                localFlow.value = localFlow.value.copy(selectedInputId = action.inputId)
            }
            is TriageAction.UpdateTankVolume -> {
                localFlow.value = localFlow.value.copy(tankVolumeText = action.raw)
            }
            is TriageAction.SetActiveRate -> {
                localFlow.value = localFlow.value.copy(isActiveRate = action.active)
            }
            is TriageAction.SetSprayHour -> {
                val hour = action.hour.coerceIn(0, 23)
                localFlow.value = localFlow.value.copy(plannedSprayHour = hour)
            }
            TriageAction.LogTreatment ->
                scope.launch(Dispatchers.IO) {
                    val (diags, msg) = delegate.logTreatment(currentState())
                    localFlow.value = localFlow.value.copy(diagnoses = diags, snackbarMessage = msg)
                }
            is TriageAction.AddBed -> handleAddBed(action)
            is TriageAction.SelectBed -> {
                scope.launch { prefsRepo.setActiveBedId(action.bedId) }
            }
            is TriageAction.DeleteTreatment ->
                scope.launch(Dispatchers.IO) {
                    dao.deleteTreatment(action.logId)
                    HarvestSafeWidget.refreshAll(app)
                    localFlow.value = localFlow.value.copy(snackbarMessage = "Treatment removed")
                }
            else -> Unit
        }
    }

    private fun handleAddBed(action: TriageAction.AddBed) {
        val current = currentState()
        if (!current.preferences.isProEffective && current.beds.size >= 1) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        scope.launch(Dispatchers.IO) {
            val msg = delegate.addBed(current, action.name, action.cropName)
            localFlow.value = localFlow.value.copy(snackbarMessage = msg)
        }
    }

    private fun handleMacroAndExports(action: TriageAction) {
        when (action) {
            TriageAction.ToggleTorch -> {
                val next = !localFlow.value.macroTorchOn
                localFlow.value = localFlow.value.copy(macroTorchOn = next)
            }
            is TriageAction.UpdateZoom -> {
                val next = action.zoom.coerceIn(1f, 4f)
                localFlow.value = localFlow.value.copy(macroZoomRatio = next)
            }
            is TriageAction.UpdateAiNotes -> {
                localFlow.value = localFlow.value.copy(aiNotes = action.notes)
            }
            is TriageAction.RunAiTriage -> runAiPhotoTriage(action.bitmap, action.overrideNotes)
            TriageAction.GenerateCompliancePdf -> exportCompliancePdf()
            TriageAction.ClearPdfRef -> {
                localFlow.value = localFlow.value.copy(exportedPdfFile = null)
            }
            is TriageAction.ImportJson ->
                scope.launch {
                    delegate.importJson(action.rawJson)
                        .onSuccess { msg ->
                            localFlow.value = localFlow.value.copy(snackbarMessage = msg)
                        }
                        .onFailure { err ->
                            localFlow.value = localFlow.value.copy(snackbarMessage = err.message)
                        }
                }
            else -> Unit
        }
    }

    private fun exportCompliancePdf() {
        val current = currentState()
        if (!current.preferences.isProEffective) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        scope.launch {
            delegate.generatePdf(current)
                .onSuccess { pdf ->
                    localFlow.value =
                        localFlow.value.copy(
                            exportedPdfFile = pdf,
                            snackbarMessage = "Compliance PDF ready: ${pdf.name}",
                        )
                }
                .onFailure { err ->
                    localFlow.value = localFlow.value.copy(snackbarMessage = err.message)
                }
        }
    }

    private fun handleBillingAndPrefs(action: TriageAction) {
        when (action) {
            is TriageAction.SetMetricUnits -> {
                scope.launch { prefsRepo.setMetricUnits(action.enabled) }
            }
            is TriageAction.SetDynamicColor -> {
                scope.launch { prefsRepo.setDynamicColor(action.enabled) }
            }
            is TriageAction.SetProPreview -> {
                scope.launch { prefsRepo.setProPreviewEnabled(action.enabled) }
            }
            is TriageAction.ShowPaywall -> {
                localFlow.value = localFlow.value.copy(showPaywall = action.visible)
            }
            is TriageAction.PurchasePro -> {
                billingManager.launchPurchase(action.activity, action.productId)
            }
            TriageAction.RestorePurchases -> billingManager.restorePurchases()
            is TriageAction.SignInGoogle ->
                scope.launch {
                    delegate.signIn(action.activity)
                        .onSuccess { status ->
                            localFlow.value =
                                localFlow.value.copy(
                                    cloudStatus = status,
                                    snackbarMessage = "Signed in as ${status.email}",
                                )
                        }
                        .onFailure { err ->
                            localFlow.value = localFlow.value.copy(snackbarMessage = err.message)
                        }
                }
            TriageAction.SignOut ->
                scope.launch {
                    val status = delegate.signOut()
                    localFlow.value =
                        localFlow.value.copy(
                            cloudStatus = status,
                            snackbarMessage = "Signed out of cloud sync",
                        )
                }
            TriageAction.SyncCloud -> launchCloudSync()
            TriageAction.TestPhiAlert -> {
                val message = delegate.postTestPhiAlert(currentState())
                localFlow.value = localFlow.value.copy(snackbarMessage = message)
            }
            TriageAction.DismissSnackbar -> {
                localFlow.value = localFlow.value.copy(snackbarMessage = null)
            }
            else -> Unit
        }
    }

    private fun launchCloudSync() {
        val current = currentState()
        if (!current.preferences.isProEffective) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        scope.launch {
            delegate.syncBackup(current)
                .onSuccess { msg ->
                    val nextStatus = current.cloudStatus.copy(lastSyncSummary = msg)
                    localFlow.value =
                        localFlow.value.copy(
                            cloudStatus = nextStatus,
                            snackbarMessage = msg,
                        )
                }
                .onFailure { err ->
                    localFlow.value = localFlow.value.copy(snackbarMessage = err.message)
                }
        }
    }

    private fun recomputeTriage(
        cropId: String = localFlow.value.selectedCropId,
        zone: CanopyZone = localFlow.value.selectedZone,
        pattern: SymptomPattern = localFlow.value.selectedPattern,
        clues: Set<FieldClue> = localFlow.value.selectedClues,
    ) {
        val eval = SymptomTriageEngine.evaluate(cropId, zone, pattern, clues)
        localFlow.value =
            localFlow.value.copy(
                selectedCropId = cropId,
                selectedZone = zone,
                selectedPattern = pattern,
                selectedClues = clues,
                evaluation = eval,
                selectedInputId = eval.primary.condition.recommendedInputId,
            )
    }

    private fun runAiPhotoTriage(
        bitmap: Bitmap?,
        overrideNotes: String?,
    ) {
        val current = currentState()
        if (!current.preferences.isProEffective) {
            localFlow.value = localFlow.value.copy(showPaywall = true)
            return
        }
        val noteToUse = overrideNotes ?: current.aiNotes
        localFlow.value = localFlow.value.copy(aiAnalyzing = true, aiNotes = noteToUse)
        scope.launch {
            val cropName = current.evaluation.crop.name
            val report = aiService.analyzeLeafLesion(cropName, noteToUse, bitmap)
            localFlow.value = localFlow.value.copy(aiAnalyzing = false, aiReport = report)
        }
    }
}
