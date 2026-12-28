package com.northfield.croptriage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.croptriage.R
import com.northfield.croptriage.domain.engine.CropCatalog
import com.northfield.croptriage.domain.model.CropSpecies
import com.northfield.croptriage.domain.model.DiagnosisCategory
import com.northfield.croptriage.domain.model.FieldClue
import com.northfield.croptriage.domain.model.SymptomPattern
import com.northfield.croptriage.ui.TriageAction
import com.northfield.croptriage.ui.TriageDestination
import com.northfield.croptriage.ui.TriageUiState
import com.northfield.croptriage.ui.components.LeafAtlasCanvasCard

@Composable
fun TriageTreeScreen(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredCrops =
        remember(state.cropQuery) {
            val q = state.cropQuery.trim().lowercase()
            if (q.isEmpty()) {
                CropCatalog.crops
            } else {
                CropCatalog.crops.filter {
                    it.name.lowercase().contains(q) || it.botanicalName.lowercase().contains(q)
                }
            }
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TriageHeaderSection(onReset = { onAction(TriageAction.ResetTree) })
        CropSelectorSection(
            query = state.cropQuery,
            selectedCropId = state.selectedCropId,
            crops = filteredCrops,
            onQueryChange = { onAction(TriageAction.FilterCrops(it)) },
            onSelectCrop = { onAction(TriageAction.SelectCrop(it)) },
        )
        AtlasSection(state = state, onAction = onAction)
        PatternSelectorSection(selected = state.selectedPattern, onAction = onAction)
        ClueSelectorSection(selected = state.selectedClues, onAction = onAction)
        DiagnosisResultCard(state = state, onAction = onAction)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AtlasSection(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.triage_step_atlas),
            style = MaterialTheme.typography.titleMedium,
        )
        LeafAtlasCanvasCard(
            selectedZone = state.selectedZone,
            selectedPattern = state.selectedPattern,
            onSelectZone = { onAction(TriageAction.SelectZone(it)) },
        )
        Text(
            text = state.evaluation.mobilityExplanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatternSelectorSection(
    selected: SymptomPattern,
    onAction: (TriageAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.triage_pattern_label),
            style = MaterialTheme.typography.titleSmall,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SymptomPattern.entries.forEach { pattern ->
                FilterChip(
                    selected = selected == pattern,
                    onClick = { onAction(TriageAction.SelectPattern(pattern)) },
                    label = { Text(patternLabel(pattern)) },
                    modifier = Modifier.testTag("pattern_${pattern.name}"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClueSelectorSection(
    selected: Set<FieldClue>,
    onAction: (TriageAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.triage_field_check_label),
            style = MaterialTheme.typography.titleSmall,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FieldClue.entries.forEach { clue ->
                FilterChip(
                    selected = clue in selected,
                    onClick = { onAction(TriageAction.ToggleClue(clue)) },
                    label = { Text(clueLabel(clue)) },
                    modifier = Modifier.testTag("clue_${clue.name}"),
                )
            }
        }
    }
}

@Composable
private fun TriageHeaderSection(onReset: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.triage_header_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.triage_header_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onReset,
            modifier = Modifier.testTag("btn_reset_triage"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.btn_reset_triage),
            )
        }
    }
}

@Composable
private fun CropSelectorSection(
    query: String,
    selectedCropId: String,
    crops: List<CropSpecies>,
    onQueryChange: (String) -> Unit,
    onSelectCrop: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.triage_step_crop),
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(stringResource(R.string.triage_crop_search_hint)) },
            singleLine = true,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("input_crop_search"),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(crops, key = { it.id }) { crop ->
                CropChip(
                    crop = crop,
                    selected = crop.id == selectedCropId,
                    onClick = { onSelectCrop(crop.id) },
                )
            }
        }
    }
}

@Composable
private fun CropChip(
    crop: CropSpecies,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color =
            if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        modifier =
            Modifier
                .border(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(0.4f),
                    RoundedCornerShape(14.dp),
                )
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .testTag("crop_chip_${crop.id}"),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = crop.name,
                style = MaterialTheme.typography.labelLarge,
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "pH ${crop.optimalPhMin}-${crop.optimalPhMax}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DiagnosisResultCard(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
) {
    val primary = state.evaluation.primary
    val condition = primary.condition

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                .padding(16.dp)
                .testTag("card_diagnosis_result"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DiagnosisHeaderRow(confidence = primary.confidencePercent, name = condition.name)
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
            Text(
                text = categoryLabel(condition.category),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Text(text = primary.rationale, style = MaterialTheme.typography.bodySmall)
        LookAlikeGuardBox(warning = condition.lookAlikeWarning)
        Text(text = stringResource(R.string.diagnosis_action_title), style = MaterialTheme.typography.labelLarge)
        Text(text = condition.organicAction, style = MaterialTheme.typography.bodyMedium)
        state.evaluation.runnerUp?.let { runner ->
            Text(
                text = stringResource(R.string.diagnosis_runner_up, runner.condition.name),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DiagnosisActionButtons(onAction = onAction)
    }
}

@Composable
private fun DiagnosisHeaderRow(
    confidence: Int,
    name: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.diagnosis_primary_badge),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.diagnosis_confidence_label, confidence),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
    Text(
        text = name,
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.testTag("diagnosis_title"),
    )
}

@Composable
private fun LookAlikeGuardBox(warning: String) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = stringResource(R.string.diagnosis_lookalike_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = warning,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun DiagnosisActionButtons(onAction: (TriageAction) -> Unit) {
    Button(
        onClick = { onAction(TriageAction.OpenIpmForDiagnosis) },
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_open_ipm_mixer"),
    ) {
        Icon(Icons.Rounded.Science, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.btn_open_ipm_mixer))
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = { onAction(TriageAction.LogTreatment) },
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_log_to_bed"),
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_log_to_bed), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = { onAction(TriageAction.Navigate(TriageDestination.MACRO_AI)) },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_ai_photo_triage"),
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.btn_ai_photo_triage), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun patternLabel(pattern: SymptomPattern): String =
    when (pattern) {
        SymptomPattern.UNIFORM_YELLOW -> stringResource(R.string.pattern_uniform_yellow)
        SymptomPattern.INTERVEINAL_CHLOROSIS -> stringResource(R.string.pattern_interveinal_chlorosis)
        SymptomPattern.PURPLE_VEINS -> stringResource(R.string.pattern_purple_veins)
        SymptomPattern.SCORCHED_MARGINS -> stringResource(R.string.pattern_scorched_margins)
        SymptomPattern.BLOSSOM_ROT -> stringResource(R.string.pattern_blossom_rot)
        SymptomPattern.CONCENTRIC_RINGS -> stringResource(R.string.pattern_concentric_rings)
        SymptomPattern.POWDERY_WHITE -> stringResource(R.string.pattern_powdery_white)
        SymptomPattern.UNDERSIDE_STIPPLE -> stringResource(R.string.pattern_underside_stipple)
    }

@Composable
private fun clueLabel(clue: FieldClue): String =
    when (clue) {
        FieldClue.WET_SOIL -> stringResource(R.string.triage_clue_wet_soil)
        FieldClue.ALKALINE_SOIL -> stringResource(R.string.triage_clue_alkaline_soil)
        FieldClue.UNDERSIDE_MITES -> stringResource(R.string.triage_clue_underside_mites)
        FieldClue.HEAT_DROUGHT -> stringResource(R.string.triage_clue_heat_drought)
    }

@Composable
private fun categoryLabel(category: DiagnosisCategory): String =
    when (category) {
        DiagnosisCategory.MOBILE_NUTRIENT -> stringResource(R.string.diagnosis_category_mobile)
        DiagnosisCategory.IMMOBILE_NUTRIENT -> stringResource(R.string.diagnosis_category_immobile)
        DiagnosisCategory.FUNGAL_OOMYCETE -> stringResource(R.string.diagnosis_category_fungal)
        DiagnosisCategory.SAP_PEST -> stringResource(R.string.diagnosis_category_pest)
    }
