package com.northfield.croptriage.domain.export

import com.northfield.croptriage.domain.model.CloudBackupPayload
import com.northfield.croptriage.domain.model.GardenBedSnapshot
import com.northfield.croptriage.domain.model.TreatmentLogSnapshot
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportSanitizer {
    const val MAX_IMPORT_BYTES = 512_000
    const val MAX_IMPORT_BEDS = 200
    const val MAX_IMPORT_LOGS = 2_000
    const val MAX_IMPORT_DIAGNOSES = 2_000

    private val dangerousFormulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')
    private val json =
        Json {
            ignoreUnknownKeys = true
            prettyPrint = true
        }

    private fun startsWithFormulaPrefix(raw: String): Boolean {
        val firstRaw = raw.firstOrNull()
        val firstTrimmed = raw.trimStart().firstOrNull()
        return firstRaw in dangerousFormulaPrefixes || firstTrimmed in dangerousFormulaPrefixes
    }

    fun sanitizeCsvCell(raw: String): String {
        val safeValue = if (startsWithFormulaPrefix(raw)) "'$raw" else raw
        val escaped = safeValue.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun buildTreatmentCsv(
        beds: List<GardenBedSnapshot>,
        logs: List<TreatmentLogSnapshot>,
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val header =
            listOf(
                "Bed",
                "Crop",
                "Condition",
                "OMRI Input",
                "Dose",
                "PHI Days",
                "Applied Date",
                "Safe Harvest Date",
            ).joinToString(",") { sanitizeCsvCell(it) }

        val rows =
            logs.map { log ->
                val bedName = beds.firstOrNull { it.id == log.bedId }?.name ?: log.bedName
                listOf(
                    bedName,
                    log.cropName,
                    log.conditionName,
                    log.inputName,
                    log.doseSummary,
                    log.phiDays.toString(),
                    dateFormat.format(Date(log.appliedAtMillis)),
                    dateFormat.format(Date(log.safeHarvestMillis)),
                ).joinToString(",") { sanitizeCsvCell(it) }
            }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildPlainTextSchedule(
        beds: List<GardenBedSnapshot>,
        logs: List<TreatmentLogSnapshot>,
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        if (logs.isEmpty()) {
            return "CropTriage Garden Ledger: No treatments logged yet (${beds.size} active bed(s))."
        }
        val lines =
            mutableListOf(
                "CropTriage Organic IPM & PHI Schedule",
                "=====================================",
            )
        logs.forEach { log ->
            val safeDate = dateFormat.format(Date(log.safeHarvestMillis))
            lines.add(
                "- ${log.bedName} (${log.cropName}): ${log.inputName} [${log.doseSummary}] | " +
                    "PHI ${log.phiDays}d | Safe Harvest: $safeDate",
            )
        }
        return lines.joinToString("\n")
    }

    fun encodeBackupJson(payload: CloudBackupPayload): String =
        json.encodeToString(CloudBackupPayload.serializer(), payload)

    fun decodeBackupJsonValidated(rawJson: String): Result<CloudBackupPayload> {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 512 KB safety limit."))
        }
        return runCatching {
            val payload = json.decodeFromString(CloudBackupPayload.serializer(), rawJson)
            require(payload.beds.size <= MAX_IMPORT_BEDS) { "Too many beds in backup." }
            require(payload.treatments.size <= MAX_IMPORT_LOGS) { "Too many treatment logs in backup." }
            require(payload.diagnoses.size <= MAX_IMPORT_DIAGNOSES) { "Too many diagnoses in backup." }
            payload
        }
    }
}
