package com.northfield.croptriage

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.croptriage.ui.CropTriageViewModel
import com.northfield.croptriage.ui.ExportKind
import com.northfield.croptriage.ui.TriageAction
import com.northfield.croptriage.ui.TriageDestination
import com.northfield.croptriage.ui.TriageUiState
import com.northfield.croptriage.ui.components.PaywallBottomSheet
import com.northfield.croptriage.ui.screens.BedLogScreen
import com.northfield.croptriage.ui.screens.IpmMixerScreen
import com.northfield.croptriage.ui.screens.MacroScannerScreen
import com.northfield.croptriage.ui.screens.SettingsScreen
import com.northfield.croptriage.ui.screens.TriageTreeScreen
import com.northfield.croptriage.ui.theme.CropTriageTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CropTriageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleShortcutDestination(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CropTriageTheme(useDynamicColor = state.preferences.useDynamicColor) {
                CropTriageRootShell(state = state, viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutDestination(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBillingOnResume()
    }

    private fun handleShortcutDestination(intent: Intent?) {
        when (intent?.getStringExtra("destination")) {
            "macro" -> viewModel.dispatch(TriageAction.Navigate(TriageDestination.MACRO_AI))
            "ipm" -> viewModel.dispatch(TriageAction.Navigate(TriageDestination.IPM_MIXER))
            "beds" -> viewModel.dispatch(TriageAction.Navigate(TriageDestination.BED_LOG))
            "triage" -> viewModel.dispatch(TriageAction.Navigate(TriageDestination.TRIAGE))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CropTriageRootShell(
    state: TriageUiState,
    viewModel: CropTriageViewModel,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val exportJsonLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json"),
        ) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        val payload = viewModel.buildExport(ExportKind.BACKUP_JSON)
                        out.write(payload.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }

    val importJsonLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                val text =
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            stream.readBytes().toString(Charsets.UTF_8)
                        }
                    }.getOrNull()
                if (!text.isNullOrBlank()) viewModel.dispatch(TriageAction.ImportJson(text))
            }
        }

    BackHandler(enabled = state.destination != TriageDestination.TRIAGE) {
        viewModel.dispatch(TriageAction.Navigate(TriageDestination.TRIAGE))
    }

    RootSideEffects(state = state, viewModel = viewModel, snackbarHostState = snackbarHostState, context = context)

    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { HerbariumTopBar(state = state, onAction = viewModel::dispatch) },
        bottomBar = {
            DecisionTreeBottomRail(
                active = state.destination,
                onSelect = { viewModel.dispatch(TriageAction.Navigate(it)) },
            )
        },
    ) { innerPadding ->
        DestinationHost(
            state = state,
            viewModel = viewModel,
            innerPadding = innerPadding,
            onExportJson = { exportJsonLauncher.launch("croptriage-backup.json") },
            onImportJson = { importJsonLauncher.launch(arrayOf("application/json")) },
        )
    }

    if (state.showPaywall) {
        PaywallBottomSheet(
            billing = state.billing,
            onAction = viewModel::dispatch,
            onDismiss = { viewModel.dispatch(TriageAction.ShowPaywall(false)) },
        )
    }
}

@Composable
private fun RootSideEffects(
    state: TriageUiState,
    viewModel: CropTriageViewModel,
    snackbarHostState: SnackbarHostState,
    context: Context,
) {
    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dispatch(TriageAction.DismissSnackbar)
    }
    LaunchedEffect(state.exportedPdfFile) {
        val file = state.exportedPdfFile ?: return@LaunchedEffect
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            context.startActivity(Intent.createChooser(shareIntent, file.name))
        }
        viewModel.dispatch(TriageAction.ClearPdfRef)
    }
}

@Composable
private fun DestinationHost(
    state: TriageUiState,
    viewModel: CropTriageViewModel,
    innerPadding: PaddingValues,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    val context = LocalContext.current
    val contentModifier = Modifier.padding(innerPadding)
    when (state.destination) {
        TriageDestination.TRIAGE ->
            TriageTreeScreen(
                state = state,
                onAction = viewModel::dispatch,
                modifier = contentModifier,
            )
        TriageDestination.IPM_MIXER ->
            IpmMixerScreen(
                state = state,
                onAction = viewModel::dispatch,
                modifier = contentModifier,
            )
        TriageDestination.MACRO_AI ->
            MacroScannerScreen(
                state = state,
                onAction = viewModel::dispatch,
                modifier = contentModifier,
            )
        TriageDestination.BED_LOG ->
            BedLogScreen(
                state = state,
                onAction = viewModel::dispatch,
                onShareCsv = { shareText(context, viewModel.buildExport(ExportKind.CSV), "text/csv", "Export CSV") },
                onSharePlainText = {
                    shareText(context, viewModel.buildExport(ExportKind.PLAIN_TEXT), "text/plain", "Share Schedule")
                },
                modifier = contentModifier,
            )
        TriageDestination.SETTINGS ->
            SettingsScreen(
                state = state,
                onAction = viewModel::dispatch,
                onExportJsonBackup = onExportJson,
                onImportJsonBackup = onImportJson,
                modifier = contentModifier,
            )
    }
}

private fun shareText(
    context: Context,
    payload: String,
    mime: String,
    chooserTitle: String,
) {
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_TEXT, payload)
        }
    runCatching { context.startActivity(Intent.createChooser(intent, chooserTitle)) }
}

@Composable
private fun HerbariumTopBar(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (state.destination != TriageDestination.TRIAGE) {
                IconButton(
                    onClick = { onAction(TriageAction.Navigate(TriageDestination.TRIAGE)) },
                    modifier = Modifier.testTag("btn_back_home"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back),
                    )
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = state.evaluation.crop.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color =
                    if (state.preferences.isProEffective) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                shape = RoundedCornerShape(10.dp),
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onAction(TriageAction.ShowPaywall(true)) }
                        .testTag("badge_tier_status"),
            ) {
                Text(
                    text =
                        if (state.preferences.isProEffective) {
                            stringResource(R.string.tier_pro)
                        } else {
                            stringResource(R.string.tier_free)
                        },
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            IconButton(
                onClick = { onAction(TriageAction.Navigate(TriageDestination.SETTINGS)) },
                modifier = Modifier.testTag("btn_top_settings"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.cd_open_settings),
                )
            }
        }
    }
}

@Composable
private fun DecisionTreeBottomRail(
    active: TriageDestination,
    onSelect: (TriageDestination) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        RailDestinationButton(
            label = stringResource(R.string.nav_triage),
            icon = Icons.Rounded.Eco,
            selected = active == TriageDestination.TRIAGE,
            onClick = { onSelect(TriageDestination.TRIAGE) },
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("nav_triage"),
        )
        RailDestinationButton(
            label = stringResource(R.string.nav_ipm),
            icon = Icons.Rounded.Science,
            selected = active == TriageDestination.IPM_MIXER,
            onClick = { onSelect(TriageDestination.IPM_MIXER) },
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("nav_ipm"),
        )
        RailDestinationButton(
            label = stringResource(R.string.nav_macro),
            icon = Icons.Rounded.CameraAlt,
            selected = active == TriageDestination.MACRO_AI,
            onClick = { onSelect(TriageDestination.MACRO_AI) },
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("nav_macro"),
        )
        RailDestinationButton(
            label = stringResource(R.string.nav_beds),
            icon = Icons.Rounded.Inventory2,
            selected = active == TriageDestination.BED_LOG,
            onClick = { onSelect(TriageDestination.BED_LOG) },
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("nav_beds"),
        )
    }
}

@Composable
private fun RailDestinationButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg =
        if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        }
    val fg =
        if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(14.dp))
                .background(bg)
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fg)
        Spacer(modifier = Modifier.padding(top = 2.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
    }
}
