package com.northfield.croptriage.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.croptriage.MainActivity
import com.northfield.croptriage.R
import com.northfield.croptriage.data.local.CropTriageDatabase
import com.northfield.croptriage.domain.engine.IpmDilutionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HarvestSafeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val summary =
            withContext(Dispatchers.IO) {
                val logs =
                    runCatching { CropTriageDatabase.getInstance(context).dao().getTreatmentsOnce() }
                        .getOrDefault(emptyList())
                val now = System.currentTimeMillis()
                val pending =
                    logs.filter { it.safeHarvestMillis > now }
                        .maxByOrNull { it.safeHarvestMillis }
                when {
                    logs.isEmpty() -> context.getString(R.string.widget_no_logs)
                    pending == null -> context.getString(R.string.widget_clear_now)
                    else -> {
                        val days = IpmDilutionEngine.remainingPhiDays(pending.safeHarvestMillis, now)
                        "${pending.cropName}: " + context.getString(R.string.widget_wait_days, days)
                    }
                }
            }

        provideContent {
            HarvestSafeWidgetContent(
                title = context.getString(R.string.widget_title),
                statusLine = summary,
                duskLine = context.getString(R.string.widget_dusk_window),
            )
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val widget = HarvestSafeWidget()
                manager.getGlanceIds(HarvestSafeWidget::class.java).forEach { glanceId ->
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

@Composable
private fun HarvestSafeWidgetContent(
    title: String,
    statusLine: String,
    duskLine: String,
) {
    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .background(Color(0xFFF7F5EE))
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
    ) {
        Text(
            text = title,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFF2E7D32)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
        )
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = statusLine,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFF172118)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                ),
        )
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = duskLine,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFFB85C28)),
                    fontSize = 12.sp,
                ),
        )
    }
}

class HarvestSafeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HarvestSafeWidget()
}
