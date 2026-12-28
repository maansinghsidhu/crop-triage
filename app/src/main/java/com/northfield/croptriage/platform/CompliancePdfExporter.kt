package com.northfield.croptriage.platform

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.croptriage.domain.model.GardenBedSnapshot
import com.northfield.croptriage.domain.model.TreatmentLogSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CompliancePdfExporter {
    suspend fun exportCompliancePdf(
        context: Context,
        beds: List<GardenBedSnapshot>,
        logs: List<TreatmentLogSnapshot>,
    ): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val outFile = File(exportsDir, "croptriage_ipm_compliance.pdf")
                val doc = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas

                val titlePaint =
                    Paint().apply {
                        textSize = 18f
                        isFakeBoldText = true
                        color = android.graphics.Color.rgb(46, 125, 50)
                    }
                val headerPaint =
                    Paint().apply {
                        textSize = 12f
                        isFakeBoldText = true
                        color = android.graphics.Color.rgb(23, 33, 24)
                    }
                val bodyPaint =
                    Paint().apply {
                        textSize = 10.5f
                        color = android.graphics.Color.rgb(40, 48, 42)
                    }

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                var y = 48f
                canvas.drawText("CropTriage Organic IPM & PHI Compliance Ledger", 40f, y, titlePaint)
                y += 22f
                canvas.drawText(
                    "Generated: ${dateFormat.format(Date())} | Beds: ${beds.size} | Entries: ${logs.size}",
                    40f,
                    y,
                    bodyPaint,
                )
                y += 26f
                canvas.drawText("Date | Bed & Crop | OMRI Input & Dose | Safe Harvest", 40f, y, headerPaint)
                y += 18f

                val maxRows = 32
                if (logs.isEmpty()) {
                    canvas.drawText("No treatments recorded yet.", 40f, y, bodyPaint)
                } else {
                    logs.take(maxRows).forEach { log ->
                        val applied = dateFormat.format(Date(log.appliedAtMillis))
                        val safe = dateFormat.format(Date(log.safeHarvestMillis))
                        val line =
                            "$applied | ${log.bedName} (${log.cropName}) | " +
                                "${log.inputName} (${log.doseSummary}) | PHI ${log.phiDays}d ($safe)"
                        canvas.drawText(line.take(88), 40f, y, bodyPaint)
                        y += 18f
                    }
                }

                doc.finishPage(page)
                FileOutputStream(outFile).use { stream ->
                    doc.writeTo(stream)
                }
                doc.close()
                outFile
            }
        }
}
