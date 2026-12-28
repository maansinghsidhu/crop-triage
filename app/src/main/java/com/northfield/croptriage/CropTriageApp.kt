package com.northfield.croptriage

import android.app.Application
import com.northfield.croptriage.data.ai.PlantPathologyAiService
import com.northfield.croptriage.data.billing.PlayBillingManager
import com.northfield.croptriage.data.cloud.CropCloudSyncRepository
import com.northfield.croptriage.data.local.CropTriageDatabase
import com.northfield.croptriage.data.preferences.UserPreferencesRepository
import com.northfield.croptriage.platform.PhiNotificationHelper

class CropTriageApp : Application() {
    val database: CropTriageDatabase by lazy { CropTriageDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val billingManager: PlayBillingManager by lazy { PlayBillingManager(this, preferencesRepository) }
    val aiService: PlantPathologyAiService by lazy { PlantPathologyAiService(this) }
    val cloudSyncRepository: CropCloudSyncRepository by lazy { CropCloudSyncRepository(this) }

    override fun onCreate() {
        super.onCreate()
        PhiNotificationHelper.ensureChannel(this)
    }
}
