package com.northfield.croptriage.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun MacroLoupeReticleCanvas(
    zoomRatio: Float,
    torchActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val ringColor = if (torchActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val guideColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.33f

        // Outer calibration ring
        drawCircle(
            color = ringColor,
            radius = radius,
            center = center,
            style = Stroke(width = 4f),
        )
        // Inner 2mm mite/spore check ring scaled slightly with zoom
        val innerScale = (0.42f / zoomRatio.coerceIn(1f, 4f)) + 0.18f
        drawCircle(
            color = guideColor,
            radius = radius * innerScale,
            center = center,
            style = Stroke(width = 2.2f),
        )

        // Millimeter scale ticks along horizontal axis
        val tickCount = 10
        val startX = center.x - radius * 0.85f
        val endX = center.x + radius * 0.85f
        val step = (endX - startX) / tickCount
        for (i in 0..tickCount) {
            val x = startX + i * step
            val tickHalf = if (i % 5 == 0) 14f else 7f
            drawLine(
                color = guideColor,
                start = Offset(x, center.y - tickHalf),
                end = Offset(x, center.y + tickHalf),
                strokeWidth = 2f,
            )
        }

        // Corner herbarium brackets
        val pad = 24f
        val len = 28f
        val bracketRect = Size(size.width - pad * 2, size.height - pad * 2)
        drawLine(ringColor, Offset(pad, pad), Offset(pad + len, pad), 4f)
        drawLine(ringColor, Offset(pad, pad), Offset(pad, pad + len), 4f)
        drawLine(ringColor, Offset(pad + bracketRect.width, pad), Offset(pad + bracketRect.width - len, pad), 4f)
        drawLine(ringColor, Offset(pad + bracketRect.width, pad), Offset(pad + bracketRect.width, pad + len), 4f)
    }
}
