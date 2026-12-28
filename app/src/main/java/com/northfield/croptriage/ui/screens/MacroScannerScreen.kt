package com.northfield.croptriage.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.croptriage.R
import com.northfield.croptriage.domain.model.AiLesionReport
import com.northfield.croptriage.ui.TriageAction
import com.northfield.croptriage.ui.TriageUiState
import com.northfield.croptriage.ui.components.MacroLoupeReticleCanvas
import java.util.Locale

@Composable
fun MacroScannerScreen(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { hasCameraPermission = it }

    val pickerLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent(),
        ) { uri: Uri? ->
            if (uri != null) {
                capturedBitmap = decodeBitmapFromUri(context, uri)
                onAction(TriageAction.RunAiTriage(capturedBitmap))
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
        Column {
            Text(text = stringResource(R.string.macro_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.macro_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        MacroReticleCard(
            hasCameraPermission = hasCameraPermission,
            torchOn = state.macroTorchOn,
            zoomRatio = state.macroZoomRatio,
            onRequestCamera = { cameraLauncher.launch(Manifest.permission.CAMERA) },
            onToggleTorch = { onAction(TriageAction.ToggleTorch) },
            onZoomChange = { onAction(TriageAction.UpdateZoom(it)) },
        )
        AiTriageControls(
            state = state,
            onAction = onAction,
            onCaptureAnalyze = { onAction(TriageAction.RunAiTriage(capturedBitmap)) },
            onPickPhoto = { pickerLauncher.launch("image/*") },
        )
        if (!state.preferences.isProEffective) {
            ProAiLockedBanner(onUnlock = { onAction(TriageAction.ShowPaywall(true)) })
        }
        if (state.aiAnalyzing) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.width(12.dp))
                Text(stringResource(R.string.macro_analyzing))
            }
        }
        state.aiReport?.let { report -> AiReportCard(report = report) }
    }
}

@Composable
private fun AiTriageControls(
    state: TriageUiState,
    onAction: (TriageAction) -> Unit,
    onCaptureAnalyze: () -> Unit,
    onPickPhoto: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = state.aiNotes,
            onValueChange = { onAction(TriageAction.UpdateAiNotes(it)) },
            label = { Text(stringResource(R.string.macro_ai_notes_hint)) },
            singleLine = true,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_notes"),
        )
        Button(
            onClick = onCaptureAnalyze,
            enabled = !state.aiAnalyzing,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_capture_analyze_ai"),
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.macro_capture_analyze))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onPickPhoto,
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_leaf_photo"),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.macro_pick_photo))
            }
            OutlinedButton(
                onClick = {
                    onAction(
                        TriageAction.RunAiTriage(
                            bitmap = null,
                            overrideNotes = "Concentric dark target rings on lower leaves",
                        ),
                    )
                },
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_sample_blight"),
            ) {
                Text(stringResource(R.string.macro_sample_blight))
            }
        }
    }
}

@Composable
private fun ProAiLockedBanner(onUnlock: () -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.macro_ai_pro_locked),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Button(
            onClick = onUnlock,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_unlock_pro_ai"),
        ) {
            Text(stringResource(R.string.macro_unlock_pro))
        }
    }
}

@Composable
private fun MacroReticleCard(
    hasCameraPermission: Boolean,
    torchOn: Boolean,
    zoomRatio: Float,
    onRequestCamera: () -> Unit,
    onToggleTorch: () -> Unit,
    onZoomChange: (Float) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(0.45f), RoundedCornerShape(20.dp))
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            if (hasCameraPermission) {
                CameraXMacroViewport(torchOn = torchOn, zoomRatio = zoomRatio, modifier = Modifier.matchParentSize())
            } else {
                CameraPermissionPlaceholder(onRequestCamera = onRequestCamera)
            }
            MacroLoupeReticleCanvas(
                zoomRatio = zoomRatio,
                torchActive = torchOn,
                modifier = Modifier.matchParentSize(),
            )
        }
        MacroTorchZoomControls(
            torchOn = torchOn,
            zoomRatio = zoomRatio,
            onToggleTorch = onToggleTorch,
            onZoomChange = onZoomChange,
        )
    }
}

@Composable
private fun CameraPermissionPlaceholder(onRequestCamera: () -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.CameraAlt,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.macro_permission_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onRequestCamera,
            modifier =
                Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_grant_camera"),
        ) {
            Text(stringResource(R.string.macro_grant_camera))
        }
    }
}

@Composable
private fun MacroTorchZoomControls(
    torchOn: Boolean,
    zoomRatio: Float,
    onToggleTorch: () -> Unit,
    onZoomChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onToggleTorch,
            modifier =
                Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_macro_torch"),
        ) {
            Icon(
                imageVector = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(6.dp))
            val torchLabel = if (torchOn) R.string.macro_torch_on else R.string.macro_torch_off
            Text(stringResource(torchLabel))
        }
        Text(text = String.format(Locale.US, "%.1fx", zoomRatio), style = MaterialTheme.typography.labelLarge)
    }
    Slider(
        value = zoomRatio,
        onValueChange = onZoomChange,
        valueRange = 1.0f..4.0f,
        modifier = Modifier.testTag("slider_macro_zoom"),
    )
}

@Composable
private fun CameraXMacroViewport(
    torchOn: Boolean,
    zoomRatio: Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        future.addListener(
            {
                runCatching {
                    val provider = future.get()
                    val preview =
                        Preview.Builder().build().also { p ->
                            p.surfaceProvider = previewView.surfaceProvider
                        }
                    provider.unbindAll()
                    boundCamera =
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                        )
                }
            },
            executor,
        )
        onDispose { runCatching { future.get().unbindAll() } }
    }

    LaunchedEffect(boundCamera, torchOn, zoomRatio) {
        boundCamera?.cameraControl?.let { ctrl ->
            runCatching {
                ctrl.enableTorch(torchOn)
                ctrl.setZoomRatio(zoomRatio)
            }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

@Composable
private fun AiReportCard(report: AiLesionReport) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
                .padding(16.dp)
                .testTag("card_ai_report"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
            Text(
                text =
                    if (report.isOfflineFallback) {
                        stringResource(R.string.macro_offline_fallback_badge)
                    } else {
                        stringResource(R.string.macro_live_ai_badge)
                    },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Text(text = report.conditionName, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "${report.category} • ${report.confidencePercent}%",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(text = report.reasoning, style = MaterialTheme.typography.bodyMedium)
        Text(text = report.omriTreatment, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = report.phiWarning,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

private fun decodeBitmapFromUri(
    context: android.content.Context,
    uri: Uri,
): Bitmap? =
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    }.getOrNull()
