package com.northfield.croptriage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.croptriage.R
import com.northfield.croptriage.domain.engine.CropCatalog
import com.northfield.croptriage.domain.model.OrganicInput
import com.northfield.croptriage.ui.TriageAction
import com.northfield.croptriage.ui.TriageUiState
import com.northfield.croptriage.ui.theme.TabularMetricStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IpmMixerScreen(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text(text = stringResource(R.string.ipm_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.ipm_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        InputSelectorRow(selectedInputId = state.selectedInputId, onAction = onAction)
        TankAndRateControls(state = state, onAction = onAction)
        SprayHourControl(hour = state.plannedSprayHour, onAction = onAction)
        DilutionResultCard(state = state, onAction = onAction)
    }
}

@Composable
private fun InputSelectorRow(
    selectedInputId: String,
    onAction: (TriageAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(R.string.ipm_select_input), style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CropCatalog.organicInputs, key = { it.id }) { input ->
                OrganicInputChip(
                    input = input,
                    selected = input.id == selectedInputId,
                    onClick = { onAction(TriageAction.SelectInput(input.id)) },
                )
            }
        }
    }
}

@Composable
private fun OrganicInputChip(
    input: OrganicInput,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg =
        if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        }
    val border =
        if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline.copy(0.45f)
        }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier =
            Modifier
                .border(1.dp, border, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .testTag("input_chip_${input.id}"),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(text = input.name, style = MaterialTheme.typography.labelLarge)
            Text(
                text = input.activeIngredient,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TankAndRateControls(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = state.tankVolumeText,
            onValueChange = { onAction(TriageAction.UpdateTankVolume(it)) },
            label = {
                Text(
                    if (state.preferences.isMetricUnits) {
                        stringResource(R.string.ipm_tank_volume_l)
                    } else {
                        stringResource(R.string.ipm_tank_volume_gal)
                    },
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("input_tank_volume"),
        )
        Text(text = stringResource(R.string.ipm_rate_preset), style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !state.isActiveRate,
                onClick = { onAction(TriageAction.SetActiveRate(false)) },
                label = { Text(stringResource(R.string.ipm_rate_preventive)) },
                modifier = Modifier.testTag("btn_rate_preventive"),
            )
            FilterChip(
                selected = state.isActiveRate,
                onClick = { onAction(TriageAction.SetActiveRate(true)) },
                label = { Text(stringResource(R.string.ipm_rate_active)) },
                modifier = Modifier.testTag("btn_rate_active"),
            )
        }
    }
}

@Composable
private fun SprayHourControl(
    hour: Int,
    onAction: (TriageAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "${stringResource(R.string.ipm_spray_hour_label)}: $hour:00",
            style = MaterialTheme.typography.titleSmall,
        )
        Slider(
            value = hour.toFloat(),
            onValueChange = { onAction(TriageAction.SetSprayHour(it.toInt())) },
            valueRange = 5f..22f,
            steps = 16,
            modifier = Modifier.testTag("slider_spray_hour"),
        )
    }
}

@Composable
private fun DilutionResultCard(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
) {
    val calc = state.dilution
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val safeDateText = dateFormat.format(Date(calc.safeHarvestEpochMillis))

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(0.5f), RoundedCornerShape(20.dp))
                .padding(16.dp)
                .testTag("card_dilution_result"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.ipm_dose_result),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = if (calc.isMetric) calc.doseMetricDisplay else calc.dosePrimaryDisplay,
            style = TabularMetricStyle,
        )
        Text(
            text = if (calc.isMetric) calc.dosePrimaryDisplay else calc.doseMetricDisplay,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PhiHarvestRow(phiDays = calc.phiDays, safeDateText = safeDateText)
        PollinatorWindowBanner(pollinatorWarning = calc.pollinatorWarning)
        Text(
            text = "${stringResource(R.string.ipm_surfactant_note)}: ${calc.mixInstructions}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = { onAction(TriageAction.LogTreatment) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_ipm_log"),
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.btn_save_ipm_log))
        }
    }
}

@Composable
private fun PhiHarvestRow(
    phiDays: Int,
    safeDateText: String,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Schedule, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text =
                    if (phiDays == 0) {
                        stringResource(R.string.ipm_phi_zero)
                    } else {
                        stringResource(R.string.ipm_phi_days, phiDays)
                    },
                style = MaterialTheme.typography.labelLarge,
            )
        }
        Text(
            text = stringResource(R.string.ipm_safe_harvest_date, safeDateText),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
private fun PollinatorWindowBanner(pollinatorWarning: Boolean) {
    val beeBg =
        if (pollinatorWarning) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        }
    val beeFg =
        if (pollinatorWarning) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(beeBg)
                .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.BugReport, contentDescription = null, tint = beeFg)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text =
                if (pollinatorWarning) {
                    stringResource(R.string.ipm_pollinator_warning)
                } else {
                    stringResource(R.string.ipm_pollinator_safe)
                },
            style = MaterialTheme.typography.bodySmall,
            color = beeFg,
        )
    }
}
