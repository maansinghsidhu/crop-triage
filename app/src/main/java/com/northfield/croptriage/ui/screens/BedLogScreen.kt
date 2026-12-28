package com.northfield.croptriage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.croptriage.R
import com.northfield.croptriage.data.local.GardenBedEntity
import com.northfield.croptriage.data.local.TreatmentLogEntity
import com.northfield.croptriage.domain.engine.IpmDilutionEngine
import com.northfield.croptriage.ui.TriageAction
import com.northfield.croptriage.ui.TriageDestination
import com.northfield.croptriage.ui.TriageUiState
import com.northfield.croptriage.ui.components.PathogenAnalyticsCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BedLogScreen(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
    onShareCsv: () -> Unit,
    onSharePlainText: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddBedDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<TreatmentLogEntity?>(null) }

    LazyColumn(
        modifier =
            modifier
                .fillMaxSize()
                .testTag("lazy_beds"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { BedLogHeader(onAddClick = { showAddBedDialog = true }) }
        item {
            BedChipsRow(
                beds = state.beds,
                activeBedId = state.preferences.activeBedId,
                onSelect = { onAction(TriageAction.SelectBed(it)) },
            )
        }
        if (!state.preferences.isProEffective) {
            item {
                Text(
                    text = stringResource(R.string.beds_pro_limit_msg),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item { PathogenAnalyticsCard(treatments = state.treatments) }
        item {
            ExportButtonsSection(
                onShareCsv = onShareCsv,
                onSharePlainText = onSharePlainText,
                onGeneratePdf = { onAction(TriageAction.GenerateCompliancePdf) },
            )
        }
        if (state.treatments.isEmpty()) {
            item {
                EmptyLedgerCard(onStartTriage = { onAction(TriageAction.Navigate(TriageDestination.TRIAGE)) })
            }
        } else {
            items(state.treatments, key = { it.id }) { log ->
                TreatmentLogCard(log = log, onDeleteClick = { deleteCandidate = log })
            }
        }
    }

    if (showAddBedDialog) {
        AddBedDialog(
            defaultCrop = state.evaluation.crop.name,
            onDismiss = { showAddBedDialog = false },
            onSave = { name, crop ->
                onAction(TriageAction.AddBed(name, crop))
                showAddBedDialog = false
            },
        )
    }

    deleteCandidate?.let { candidate ->
        ConfirmDeleteDialog(
            candidate = candidate,
            onDismiss = { deleteCandidate = null },
            onConfirm = {
                onAction(TriageAction.DeleteTreatment(candidate.id))
                deleteCandidate = null
            },
        )
    }
}

@Composable
private fun BedLogHeader(onAddClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.beds_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(
            onClick = onAddClick,
            modifier =
                Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_add_bed"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.beds_add_bed))
        }
    }
}

@Composable
private fun BedChipsRow(
    beds: List<GardenBedEntity>,
    activeBedId: String,
    onSelect: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(beds, key = { it.id }) { bed ->
            val selected = bed.id == activeBedId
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
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(0.45f)
                            },
                            RoundedCornerShape(14.dp),
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(bed.id) }
                        .testTag("bed_chip_${bed.id}"),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(text = bed.name, style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = bed.cropName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportButtonsSection(
    onShareCsv: () -> Unit,
    onSharePlainText: () -> Unit,
    onGeneratePdf: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onShareCsv,
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_csv"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.beds_export_csv))
            }
            OutlinedButton(
                onClick = onSharePlainText,
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_text"),
            ) {
                Text(stringResource(R.string.beds_export_text))
            }
        }
        Button(
            onClick = onGeneratePdf,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_pdf"),
        ) {
            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.beds_export_pdf))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ConfirmDeleteDialog(
    candidate: TreatmentLogEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.beds_delete_confirm_title)) },
        text = { Text(stringResource(R.string.beds_delete_confirm_body, candidate.inputName)) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.testTag("btn_confirm_delete")) {
                Text(stringResource(R.string.btn_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

@Composable
private fun EmptyLedgerCard(onStartTriage: () -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(20.dp)
                .testTag("card_beds_empty"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = stringResource(R.string.beds_empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.beds_empty_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = onStartTriage, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.nav_triage))
        }
    }
}

@Composable
private fun TreatmentLogCard(
    log: TreatmentLogEntity,
    onDeleteClick: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val safeDate = dateFormat.format(Date(log.safeHarvestMillis))
    val daysLeft = IpmDilutionEngine.remainingPhiDays(log.safeHarvestMillis, System.currentTimeMillis())

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(0.4f), RoundedCornerShape(16.dp))
                .padding(14.dp)
                .testTag("card_treatment_log"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${log.bedName} • ${log.cropName}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = log.inputName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${log.conditionName} • ${log.doseSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text =
                    if (daysLeft == 0) {
                        stringResource(R.string.widget_clear_now)
                    } else {
                        "${stringResource(R.string.ipm_safe_harvest_date, safeDate)} ($daysLeft d)"
                    },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        IconButton(onClick = onDeleteClick) {
            Icon(imageVector = Icons.Rounded.Delete, contentDescription = stringResource(R.string.btn_delete))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AddBedDialog(
    defaultCrop: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var crop by remember { mutableStateOf(defaultCrop) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.beds_add_bed)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.beds_new_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_bed_name"),
                )
                OutlinedTextField(
                    value = crop,
                    onValueChange = { crop = it },
                    label = { Text(stringResource(R.string.beds_crop_hint)) },
                    singleLine = true,
                    modifier = Modifier.testTag("input_bed_crop"),
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, crop) }, modifier = Modifier.testTag("btn_save_bed")) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) }
        },
    )
}
