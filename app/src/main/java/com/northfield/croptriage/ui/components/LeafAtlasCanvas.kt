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

@Composable
fun LeafAtlasCanvasCard(
    selectedZone: CanopyZone,
    selectedPattern: SymptomPattern,
    onSelectZone: (CanopyZone) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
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

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val inkColor = MaterialTheme.colorScheme.onSurface
    val cardBg = MaterialTheme.colorScheme.surfaceContainer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .testTag("canvas_leaf_atlas")
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val relY = offset.y / size.height.toFloat()
                        val relX = offset.x / size.width.toFloat()
                        val tappedZone = when {
                            relX > 0.66f -> CanopyZone.STEM_FRUIT_UNDERSIDE
                            relY < 0.42f -> CanopyZone.NEW_UPPER
                            else -> CanopyZone.OLD_LOWER
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectZone(tappedZone)
                    }
                },
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val stemX = w * 0.36f

                drawRuleLines(w, h, inkColor.copy(alpha = 0.08f))
                drawSoilHorizon(w, h, secondaryColor.copy(alpha = 0.35f))

                // Main botanical stem
                drawLine(
                    color = primaryColor.copy(alpha = 0.78f),
                    start = Offset(stemX, h * 0.86f),
                    end = Offset(stemX, h * 0.16f),
                    strokeWidth = 7f,
                    cap = StrokeCap.Round,
                )

                // New / Upper canopy leaves (Immobile nutrients Ca, Fe, B)
                drawLeafCluster(
                    anchor = Offset(stemX, h * 0.28f),
                    leafWidth = w * 0.17f,
                    leafHeight = h * 0.11f,
                    baseColor = primaryColor.copy(alpha = upperAlpha),
                    veinColor = inkColor.copy(alpha = upperAlpha * 0.65f),
                    accentColor = secondaryColor,
                    isHighlighted = selectedZone == CanopyZone.NEW_UPPER,
                    pattern = selectedPattern,
                )

                // Old / Lower canopy leaves (Mobile nutrients N, P, K, Mg)
                drawLeafCluster(
                    anchor = Offset(stemX, h * 0.65f),
                    leafWidth = w * 0.24f,
                    leafHeight = h * 0.14f,
                    baseColor = primaryColor.copy(alpha = lowerAlpha),
                    veinColor = inkColor.copy(alpha = lowerAlpha * 0.65f),
                    accentColor = secondaryColor,
                    isHighlighted = selectedZone == CanopyZone.OLD_LOWER,
                    pattern = selectedPattern,
                )

                // Underside / Fruit & Stem Diagnostic Inset (right panel)
                drawUndersideInset(
                    topLeft = Offset(w * 0.65f, h * 0.14f),
                    insetSize = Size(w * 0.30f, h * 0.70f),
                    frameColor = tertiaryColor.copy(alpha = stemAlpha),
                    leafColor = primaryColor.copy(alpha = stemAlpha),
                    accentColor = secondaryColor,
                    isHighlighted = selectedZone == CanopyZone.STEM_FRUIT_UNDERSIDE,
                    pattern = selectedPattern,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ZoneSelectorPill(
                label = stringResource(R.string.triage_zone_new),
                selected = selectedZone == CanopyZone.NEW_UPPER,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectZone(CanopyZone.NEW_UPPER)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("zone_new_upper"),
            )
            ZoneSelectorPill(
                label = stringResource(R.string.triage_zone_old),
                selected = selectedZone == CanopyZone.OLD_LOWER,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectZone(CanopyZone.OLD_LOWER)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("zone_old_lower"),
            )
            ZoneSelectorPill(
                label = stringResource(R.string.triage_zone_underside),
                selected = selectedZone == CanopyZone.STEM_FRUIT_UNDERSIDE,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectZone(CanopyZone.STEM_FRUIT_UNDERSIDE)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("zone_underside"),
            )
        }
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
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(0.5f),
                shape = RoundedCornerShape(12.dp),
            )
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

private fun DrawScope.drawRuleLines(w: Float, h: Float, lineColor: Color) {
    val step = h / 6f
    for (i in 1..5) {
        drawLine(lineColor, Offset(12f, step * i), Offset(w - 12f, step * i), strokeWidth = 1.2f)
    }
}

private fun DrawScope.drawSoilHorizon(w: Float, h: Float, soilColor: Color) {
    val y = h * 0.86f
    drawLine(soilColor, Offset(18f, y), Offset(w * 0.60f, y), strokeWidth = 4f, cap = StrokeCap.Round)
}

private fun DrawScope.drawLeafCluster(
    anchor: Offset,
    leafWidth: Float,
    leafHeight: Float,
    baseColor: Color,
    veinColor: Color,
    accentColor: Color,
    isHighlighted: Boolean,
    pattern: SymptomPattern,
) {
    val leftPath = Path().apply {
        moveTo(anchor.x, anchor.y)
        cubicTo(
            anchor.x - leafWidth * 0.45f,
            anchor.y - leafHeight,
            anchor.x - leafWidth * 1.1f,
            anchor.y - leafHeight * 0.5f,
            anchor.x - leafWidth,
            anchor.y + leafHeight * 0.15f,
        )
        cubicTo(
            anchor.x - leafWidth * 0.6f,
            anchor.y + leafHeight * 0.55f,
            anchor.x - leafWidth * 0.2f,
            anchor.y + leafHeight * 0.2f,
            anchor.x,
            anchor.y,
        )
    }
    val rightPath = Path().apply {
        moveTo(anchor.x, anchor.y)
        cubicTo(
            anchor.x + leafWidth * 0.45f,
            anchor.y - leafHeight,
            anchor.x + leafWidth * 1.1f,
            anchor.y - leafHeight * 0.5f,
            anchor.x + leafWidth,
            anchor.y + leafHeight * 0.15f,
        )
        cubicTo(
            anchor.x + leafWidth * 0.6f,
            anchor.y + leafHeight * 0.55f,
            anchor.x + leafWidth * 0.2f,
            anchor.y + leafHeight * 0.2f,
            anchor.x,
            anchor.y,
        )
    }

    val fillTint = if (isHighlighted && pattern == SymptomPattern.UNIFORM_YELLOW) {
        Color(0xFFD6B94C).copy(alpha = 0.85f)
    } else if (isHighlighted && pattern == SymptomPattern.PURPLE_VEINS) {
        Color(0xFF7D4E7B).copy(alpha = 0.72f)
    } else {
        baseColor
    }

    drawPath(leftPath, fillTint)
    drawPath(rightPath, fillTint)

    if (isHighlighted) {
        drawPath(leftPath, accentColor, style = Stroke(width = 3.5f))
        drawPath(rightPath, accentColor, style = Stroke(width = 3.5f))
        drawSymptomOverlay(anchor, leafWidth, leafHeight, accentColor, pattern)
    }

    drawLine(
        veinColor,
        anchor,
        Offset(anchor.x - leafWidth * 0.78f, anchor.y - leafHeight * 0.08f),
        strokeWidth = 2.4f,
    )
    drawLine(
        veinColor,
        anchor,
        Offset(anchor.x + leafWidth * 0.78f, anchor.y - leafHeight * 0.08f),
        strokeWidth = 2.4f,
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
    topLeft: Offset,
    insetSize: Size,
    frameColor: Color,
    leafColor: Color,
    accentColor: Color,
    isHighlighted: Boolean,
    pattern: SymptomPattern,
) {
    drawRoundRect(
        color = frameColor.copy(alpha = if (isHighlighted) 0.18f else 0.08f),
        topLeft = topLeft,
        size = insetSize,
    )
    drawRoundRect(
        color = if (isHighlighted) accentColor else frameColor,
        topLeft = topLeft,
        size = insetSize,
        style = Stroke(width = if (isHighlighted) 3.5f else 1.8f),
    )

    val center = Offset(topLeft.x + insetSize.width * 0.5f, topLeft.y + insetSize.height * 0.52f)
    val r = insetSize.width * 0.32f
    drawCircle(leafColor, radius = r, center = center)
    if (isHighlighted && (pattern == SymptomPattern.BLOSSOM_ROT || pattern == SymptomPattern.UNDERSIDE_STIPPLE)) {
        drawCircle(accentColor, radius = r * 0.42f, center = Offset(center.x, center.y + r * 0.35f))
    }
}
