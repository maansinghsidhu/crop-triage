package com.northfield.croptriage.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.northfield.croptriage.MainActivity
import com.northfield.croptriage.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class PhiReminderRequest(
    val logId: String,
    val cropName: String,
    val bedName: String,
    val phiDays: Int,
    val safeHarvestMillis: Long,
)

object PhiNotificationHelper {
    const val CHANNEL_ID = "phi_harvest_alerts"
    private const val NOTIFICATION_ID_BASE = 4500

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel =
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_phi_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notif_channel_phi_desc)
            }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    fun postPhiAlert(
        context: Context,
        cropName: String,
        bedName: String,
        phiDays: Int,
        safeHarvestMillis: Long,
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val safeDateStr = dateFormat.format(Date(safeHarvestMillis))
        val body = context.getString(R.string.notif_phi_body, cropName, bedName, phiDays, safeDateStr)

        val intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra("destination", "beds")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        val pendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_today)
                .setContentTitle(context.getString(R.string.notif_phi_title))
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

        val permitted =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED

        val notificationId = NOTIFICATION_ID_BASE + (cropName.hashCode() and 0xFF)
        return if (permitted) {
            try {
                NotificationManagerCompat.from(context).notify(notificationId, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        } else {
            false
        }
    }

    fun scheduleHarvestClearanceReminder(
        context: Context,
        request: PhiReminderRequest,
    ) {
        if (request.phiDays <= 0) return
        val delayMillis = (request.safeHarvestMillis - System.currentTimeMillis()).coerceAtLeast(60_000L)
        val input =
            workDataOf(
                "cropName" to request.cropName,
                "bedName" to request.bedName,
                "phiDays" to request.phiDays,
                "safeHarvestMillis" to request.safeHarvestMillis,
            )
        val workRequest =
            OneTimeWorkRequestBuilder<PhiClearanceWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .build()
        runCatching {
            WorkManager.getInstance(context).enqueueUniqueWork(
                "phi_clearance_${request.logId}",
                ExistingWorkPolicy.REPLACE,
                workRequest,
            )
        }
    }
}

class PhiClearanceWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val cropName = inputData.getString("cropName") ?: return Result.success()
        val bedName = inputData.getString("bedName") ?: "Garden Bed"
        val phiDays = inputData.getInt("phiDays", 0)
        val safeHarvestMillis = inputData.getLong("safeHarvestMillis", System.currentTimeMillis())
        PhiNotificationHelper.postPhiAlert(applicationContext, cropName, bedName, phiDays, safeHarvestMillis)
        return Result.success()
    }
}
