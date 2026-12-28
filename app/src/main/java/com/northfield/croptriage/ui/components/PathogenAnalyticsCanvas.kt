package com.northfield.croptriage.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.croptriage.R
import com.northfield.croptriage.data.local.TreatmentLogEntity

@Composable
fun PathogenAnalyticsCard(
    treatments: List<TreatmentLogEntity>,
    modifier: Modifier = Modifier,
) {
    val mobileCount = treatments.count { it.category.contains("MOBILE") && !it.category.contains("IMMOBILE") }
    val immobileCount = treatments.count { it.category.contains("IMMOBILE") }
    val fungalCount = treatments.count { it.category.contains("FUNGAL") }
    val pestCount = treatments.count { it.category.contains("PEST") }
    val total = (mobileCount + immobileCount + fungalCount + pestCount).coerceAtLeast(1)

    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val secondary = MaterialTheme.colorScheme.secondary
    val errorColor = MaterialTheme.colorScheme.error

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(14.dp),
    ) {
        Text(
            text = stringResource(R.string.beds_analytics_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(22.dp),
        ) {
            val segments =
                listOf(
                    mobileCount to primary,
                    immobileCount to tertiary,
                    fungalCount to secondary,
                    pestCount to errorColor,
                )
            var currentX = 0f
            segments.forEach { (count, color) ->
                if (count > 0) {
                    val segW = (count.toFloat() / total.toFloat()) * size.width
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(currentX, 0f),
                        size = Size((segW - 4f).coerceAtLeast(6f), size.height),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                    currentX += segW
                }
            }
            if (treatments.isEmpty()) {
                drawRoundRect(
                    color = primary.copy(alpha = 0.2f),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(8f, 8f),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.analytics_mobile, mobileCount), style = MaterialTheme.typography.labelMedium)
            Text(
                stringResource(R.string.analytics_immobile, immobileCount),
                style = MaterialTheme.typography.labelMedium,
            )
            Text(stringResource(R.string.analytics_fungal, fungalCount), style = MaterialTheme.typography.labelMedium)
            Text(stringResource(R.string.analytics_pest, pestCount), style = MaterialTheme.typography.labelMedium)
        }
    }
}
