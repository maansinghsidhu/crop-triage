package com.northfield.croptriage.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.croptriage.R
import com.northfield.croptriage.ui.TriageAction
import com.northfield.croptriage.ui.TriageUiState

private const val PRIVACY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage"

@Composable
fun SettingsScreen(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
        SettingsToggleRow(
            title = stringResource(R.string.settings_units_label),
            subtitle =
                if (state.preferences.isMetricUnits) {
                    stringResource(R.string.settings_units_metric)
                } else {
                    stringResource(R.string.settings_units_us)
                },
            checked = state.preferences.isMetricUnits,
            onCheckedChange = { onAction(TriageAction.SetMetricUnits(it)) },
            testTag = "switch_metric_units",
        )
        SettingsToggleRow(
            title = stringResource(R.string.settings_dynamic_color),
            subtitle = stringResource(R.string.settings_dynamic_color_sub),
            checked = state.preferences.useDynamicColor,
            onCheckedChange = { onAction(TriageAction.SetDynamicColor(it)) },
            testTag = "switch_dynamic_color",
        )
        SettingsToggleRow(
            title = stringResource(R.string.settings_pro_preview_title),
            subtitle = stringResource(R.string.settings_pro_preview_sub),
            checked = state.preferences.proPreviewEnabled,
            onCheckedChange = { onAction(TriageAction.SetProPreview(it)) },
            testTag = "switch_pro_preview",
        )
        CloudSyncCard(state = state, activity = activity, onAction = onAction)
        BackupButtonsRow(onExportJsonBackup = onExportJsonBackup, onImportJsonBackup = onImportJsonBackup)
        SettingsFooterActions(
            onTestPhi = { onAction(TriageAction.TestPhiAlert) },
            onOpenPaywall = { onAction(TriageAction.ShowPaywall(true)) },
            onOpenPrivacy = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) }
            },
        )
    }
}

@Composable
private fun CloudSyncCard(
    state: TriageUiState,
    activity: Activity?,
    onAction: (TriageAction) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(0.4f), RoundedCornerShape(16.dp))
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = stringResource(R.string.settings_cloud_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text =
                if (state.cloudStatus.isSignedIn) {
                    stringResource(R.string.settings_cloud_signed_in, state.cloudStatus.email)
                } else {
                    stringResource(R.string.settings_cloud_signed_out)
                },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.cloudStatus.isSignedIn) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onAction(TriageAction.SyncCloud) },
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_cloud"),
                ) {
                    Text(stringResource(R.string.settings_btn_sync_now))
                }
                OutlinedButton(
                    onClick = { onAction(TriageAction.SignOut) },
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sign_out"),
                ) {
                    Text(stringResource(R.string.settings_btn_sign_out))
                }
            }
        } else {
            OutlinedButton(
                onClick = { activity?.let { onAction(TriageAction.SignInGoogle(it)) } },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_google_signin"),
            ) {
                Text(stringResource(R.string.settings_btn_google_signin))
            }
        }
    }
}

@Composable
private fun BackupButtonsRow(
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onExportJsonBackup,
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_json"),
        ) {
            Text(stringResource(R.string.settings_export_json))
        }
        OutlinedButton(
            onClick = onImportJsonBackup,
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_import_json"),
        ) {
            Text(stringResource(R.string.settings_import_json))
        }
    }
}

@Composable
private fun SettingsFooterActions(
    onTestPhi: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = onTestPhi,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_test_phi_alert"),
        ) {
            Text(stringResource(R.string.settings_notifications_test))
        }
        Button(
            onClick = onOpenPaywall,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_open_paywall"),
        ) {
            Text(stringResource(R.string.paywall_title))
        }
        OutlinedButton(
            onClick = onOpenPrivacy,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_privacy_policy"),
        ) {
            Text(stringResource(R.string.settings_privacy_link))
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
    }
}
