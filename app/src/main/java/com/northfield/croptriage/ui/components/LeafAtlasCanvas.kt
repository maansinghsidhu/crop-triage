package com.northfield.croptriage.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.croptriage.R
import com.northfield.croptriage.domain.model.CanopyZone
import com.northfield.croptriage.domain.model.SymptomPattern

private data class LeafClusterParams(
    val anchor: Offset,
    val width: Float,
    val height: Float,
    val baseColor: Color,
    val veinColor: Color,
)

private data class UndersideInsetParams(
    val topLeft: Offset,
    val size: Size,
    val frameColor: Color,
    val leafColor: Color,
)

@Composable
fun LeafAtlasCanvasCard(
    selectedZone: CanopyZone,
    selectedPattern: SymptomPattern,
    onSelectZone: (CanopyZone) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val cardBg = MaterialTheme.colorScheme.surfaceContainer
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, outlineColor, RoundedCornerShape(20.dp))
                .padding(14.dp),
    ) {
        LeafAtlasViewport(
            selectedZone = selectedZone,
            selectedPattern = selectedPattern,
            onZoneTapped = { zone ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectZone(zone)
            },
        )
        Spacer(modifier = Modifier.height(10.dp))
        ZoneSelectorRow(
            selectedZone = selectedZone,
            onSelect = { zone ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectZone(zone)
            },
        )
    }
}

@Composable
private fun LeafAtlasViewport(
    selectedZone: CanopyZone,
    selectedPattern: SymptomPattern,
    onZoneTapped: (CanopyZone) -> Unit,
) {
    val upperAlpha by animateFloatAsState(
        targetValue = if (selectedZone == CanopyZone.NEW_UPPER) 1f else 0.36f,
        animationSpec = spring(),
        label = "upperZone",
    )
    val lowerAlpha by animateFloatAsState(
        targetValue = if (selectedZone == CanopyZone.OLD_LOWER) 1f else 0.36f,
        animationSpec = spring(),
        label = "lowerZone",
    )
    val stemAlpha by animateFloatAsState(
        targetValue = if (selectedZone == CanopyZone.STEM_FRUIT_UNDERSIDE) 1f else 0.36f,
        animationSpec = spring(),
        label = "stemZone",
    )

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .testTag("canvas_leaf_atlas")
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val relY = offset.y / size.height.toFloat()
                        val relX = offset.x / size.width.toFloat()
                        val tapped =
                            when {
                                relX > 0.66f -> CanopyZone.STEM_FRUIT_UNDERSIDE
                                relY < 0.42f -> CanopyZone.NEW_UPPER
                                else -> CanopyZone.OLD_LOWER
                            }
                        onZoneTapped(tapped)
                    }
                },
    ) {
        LeafAtlasDiagramCanvas(
            selectedZone = selectedZone,
            selectedPattern = selectedPattern,
            upperAlpha = upperAlpha,
            lowerAlpha = lowerAlpha,
            stemAlpha = stemAlpha,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun LeafAtlasDiagramCanvas(
    selectedZone: CanopyZone,
    selectedPattern: SymptomPattern,
    upperAlpha: Float,
    lowerAlpha: Float,
    stemAlpha: Float,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val inkColor = MaterialTheme.colorScheme.onSurface

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stemX = w * 0.36f

        drawRuleLines(w, h, inkColor.copy(alpha = 0.08f))
        drawSoilHorizon(w, h, secondaryColor.copy(alpha = 0.35f))
        drawLine(
            color = primaryColor.copy(alpha = 0.78f),
            start = Offset(stemX, h * 0.86f),
            end = Offset(stemX, h * 0.16f),
            strokeWidth = 7f,
            cap = StrokeCap.Round,
        )
        drawLeafCluster(
            params =
                LeafClusterParams(
                    anchor = Offset(stemX, h * 0.28f),
                    width = w * 0.17f,
                    height = h * 0.11f,
                    baseColor = primaryColor.copy(alpha = upperAlpha),
                    veinColor = inkColor.copy(alpha = upperAlpha * 0.65f),
                ),
            accentColor = secondaryColor,
            isHighlighted = selectedZone == CanopyZone.NEW_UPPER,
            pattern = selectedPattern,
        )
        drawLeafCluster(
            params =
                LeafClusterParams(
                    anchor = Offset(stemX, h * 0.65f),
                    width = w * 0.24f,
                    height = h * 0.14f,
                    baseColor = primaryColor.copy(alpha = lowerAlpha),
                    veinColor = inkColor.copy(alpha = lowerAlpha * 0.65f),
                ),
            accentColor = secondaryColor,
            isHighlighted = selectedZone == CanopyZone.OLD_LOWER,
            pattern = selectedPattern,
        )
        drawUndersideInset(
            params =
                UndersideInsetParams(
                    topLeft = Offset(w * 0.65f, h * 0.14f),
                    size = Size(w * 0.30f, h * 0.70f),
                    frameColor = tertiaryColor.copy(alpha = stemAlpha),
                    leafColor = primaryColor.copy(alpha = stemAlpha),
                ),
            accentColor = secondaryColor,
            isHighlighted = selectedZone == CanopyZone.STEM_FRUIT_UNDERSIDE,
            pattern = selectedPattern,
        )
    }
}

@Composable
private fun ZoneSelectorRow(
    selectedZone: CanopyZone,
    onSelect: (CanopyZone) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ZoneSelectorPill(
            label = stringResource(R.string.triage_zone_new),
            selected = selectedZone == CanopyZone.NEW_UPPER,
            onClick = { onSelect(CanopyZone.NEW_UPPER) },
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("zone_new_upper"),
        )
        ZoneSelectorPill(
            label = stringResource(R.string.triage_zone_old),
            selected = selectedZone == CanopyZone.OLD_LOWER,
            onClick = { onSelect(CanopyZone.OLD_LOWER) },
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("zone_old_lower"),
        )
        ZoneSelectorPill(
            label = stringResource(R.string.triage_zone_underside),
            selected = selectedZone == CanopyZone.STEM_FRUIT_UNDERSIDE,
            onClick = { onSelect(CanopyZone.STEM_FRUIT_UNDERSIDE) },
            modifier =
                Modifier
                    .weight(1f)
                    .testTag("zone_underside"),
        )
    }
}

@Composable
private fun ZoneSelectorPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borderColor =
        if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline.copy(0.5f)
        }
    Box(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bg)
                .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 2,
        )
    }
}

private fun DrawScope.drawRuleLines(
    w: Float,
    h: Float,
    lineColor: Color,
) {
    val step = h / 6f
    for (i in 1..5) {
        drawLine(lineColor, Offset(12f, step * i), Offset(w - 12f, step * i), strokeWidth = 1.2f)
    }
}

private fun DrawScope.drawSoilHorizon(
    w: Float,
    h: Float,
    soilColor: Color,
) {
    val y = h * 0.86f
    drawLine(soilColor, Offset(18f, y), Offset(w * 0.60f, y), strokeWidth = 4f, cap = StrokeCap.Round)
}

private fun DrawScope.drawLeafCluster(
    params: LeafClusterParams,
    accentColor: Color,
    isHighlighted: Boolean,
    pattern: SymptomPattern,
) {
    val anchor = params.anchor
    val leafWidth = params.width
    val leafHeight = params.height
    val leftPath = buildLeafPath(anchor, -leafWidth, leafHeight)
    val rightPath = buildLeafPath(anchor, leafWidth, leafHeight)

    val fillTint =
        when {
            isHighlighted && pattern == SymptomPattern.UNIFORM_YELLOW -> Color(0xFFD6B94C).copy(alpha = 0.85f)
            isHighlighted && pattern == SymptomPattern.PURPLE_VEINS -> Color(0xFF7D4E7B).copy(alpha = 0.72f)
            else -> params.baseColor
        }

    drawPath(leftPath, fillTint)
    drawPath(rightPath, fillTint)

    if (isHighlighted) {
        drawPath(leftPath, accentColor, style = Stroke(width = 3.5f))
        drawPath(rightPath, accentColor, style = Stroke(width = 3.5f))
        drawSymptomOverlay(anchor, leafWidth, leafHeight, accentColor, pattern)
    }

    drawLine(
        params.veinColor,
        anchor,
        Offset(anchor.x - leafWidth * 0.78f, anchor.y - leafHeight * 0.08f),
        strokeWidth = 2.4f,
    )
    drawLine(
        params.veinColor,
        anchor,
        Offset(anchor.x + leafWidth * 0.78f, anchor.y - leafHeight * 0.08f),
        strokeWidth = 2.4f,
    )
}

private fun buildLeafPath(
    anchor: Offset,
    signedWidth: Float,
    leafHeight: Float,
): Path =
    Path().apply {
        moveTo(anchor.x, anchor.y)
        cubicTo(
            anchor.x + signedWidth * 0.45f,
            anchor.y - leafHeight,
            anchor.x + signedWidth * 1.1f,
            anchor.y - leafHeight * 0.5f,
            anchor.x + signedWidth,
            anchor.y + leafHeight * 0.15f,
        )
        cubicTo(
            anchor.x + signedWidth * 0.6f,
            anchor.y + leafHeight * 0.55f,
            anchor.x + signedWidth * 0.2f,
            anchor.y + leafHeight * 0.2f,
            anchor.x,
            anchor.y,
        )
    }

private fun DrawScope.drawSymptomOverlay(
    anchor: Offset,
    leafWidth: Float,
    leafHeight: Float,
    accentColor: Color,
    pattern: SymptomPattern,
) {
    val leftCenter = Offset(anchor.x - leafWidth * 0.55f, anchor.y - leafHeight * 0.18f)
    val rightCenter = Offset(anchor.x + leafWidth * 0.55f, anchor.y - leafHeight * 0.18f)
    when (pattern) {
        SymptomPattern.CONCENTRIC_RINGS -> {
            drawCircle(accentColor, radius = 14f, center = leftCenter, style = Stroke(2.5f))
            drawCircle(accentColor, radius = 7f, center = leftCenter, style = Stroke(2.0f))
            drawCircle(accentColor, radius = 12f, center = rightCenter, style = Stroke(2.5f))
        }
        SymptomPattern.INTERVEINAL_CHLOROSIS -> {
            drawCircle(Color(0xFFE7C547), radius = 16f, center = leftCenter)
            drawCircle(Color(0xFFE7C547), radius = 16f, center = rightCenter)
        }
        SymptomPattern.POWDERY_WHITE -> {
            listOf(-0.6f, -0.35f, 0.35f, 0.6f).forEach { dx ->
                drawCircle(Color.White.copy(alpha = 0.85f), 7f, Offset(anchor.x + leafWidth * dx, anchor.y - 4f))
            }
        }
        SymptomPattern.SCORCHED_MARGINS -> {
            drawCircle(accentColor, radius = 8f, center = Offset(anchor.x - leafWidth * 0.92f, anchor.y + 4f))
            drawCircle(accentColor, radius = 8f, center = Offset(anchor.x + leafWidth * 0.92f, anchor.y + 4f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawUndersideInset(
    params: UndersideInsetParams,
    accentColor: Color,
    isHighlighted: Boolean,
    pattern: SymptomPattern,
) {
    drawRoundRect(
        color = params.frameColor.copy(alpha = if (isHighlighted) 0.18f else 0.08f),
        topLeft = params.topLeft,
        size = params.size,
    )
    drawRoundRect(
        color = if (isHighlighted) accentColor else params.frameColor,
        topLeft = params.topLeft,
        size = params.size,
        style = Stroke(width = if (isHighlighted) 3.5f else 1.8f),
    )

    val center =
        Offset(
            params.topLeft.x + params.size.width * 0.5f,
            params.topLeft.y + params.size.height * 0.52f,
        )
    val r = params.size.width * 0.32f
    drawCircle(params.leafColor, radius = r, center = center)
    if (isHighlighted && (pattern == SymptomPattern.BLOSSOM_ROT || pattern == SymptomPattern.UNDERSIDE_STIPPLE)) {
        drawCircle(accentColor, radius = r * 0.42f, center = Offset(center.x, center.y + r * 0.35f))
    }
}
