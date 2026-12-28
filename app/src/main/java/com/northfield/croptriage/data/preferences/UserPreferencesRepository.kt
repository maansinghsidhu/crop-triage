package com.northfield.croptriage.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.cropTriagePrefs: DataStore<Preferences> by preferencesDataStore(name = "croptriage_prefs")

data class UserPreferences(
    val isMetricUnits: Boolean = false,
    val useDynamicColor: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val playBillingProActive: Boolean = false,
    val activePlanId: String = "",
    val pendingPurchase: Boolean = false,
    val activeBedId: String = "bed_default_main",
    val selectedCropId: String = "tomato_roma",
) {
    val isProEffective: Boolean
        get() = playBillingProActive || proPreviewEnabled
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_METRIC = booleanPreferencesKey("is_metric_units")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val PLAY_PRO_ACTIVE = booleanPreferencesKey("play_pro_active")
        val ACTIVE_PLAN_ID = stringPreferencesKey("active_plan_id")
        val PENDING_PURCHASE = booleanPreferencesKey("pending_purchase")
        val ACTIVE_BED_ID = stringPreferencesKey("active_bed_id")
        val SELECTED_CROP_ID = stringPreferencesKey("selected_crop_id")
    }

    val preferencesFlow: Flow<UserPreferences> =
        context.cropTriagePrefs.data.map { prefs ->
            UserPreferences(
                isMetricUnits = prefs[Keys.IS_METRIC] ?: false,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                proPreviewEnabled = prefs[Keys.PRO_PREVIEW] ?: false,
                playBillingProActive = prefs[Keys.PLAY_PRO_ACTIVE] ?: false,
                activePlanId = prefs[Keys.ACTIVE_PLAN_ID] ?: "",
                pendingPurchase = prefs[Keys.PENDING_PURCHASE] ?: false,
                activeBedId = prefs[Keys.ACTIVE_BED_ID] ?: "bed_default_main",
                selectedCropId = prefs[Keys.SELECTED_CROP_ID] ?: "tomato_roma",
            )
        }

    suspend fun getSnapshot(): UserPreferences =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setMetricUnits(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.cropTriagePrefs.edit { it[Keys.IS_METRIC] = enabled }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.cropTriagePrefs.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.cropTriagePrefs.edit { it[Keys.PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setPlayEntitlement(
        isActive: Boolean,
        planId: String,
        pending: Boolean,
    ) {
        withContext(Dispatchers.IO) {
            context.cropTriagePrefs.edit {
                it[Keys.PLAY_PRO_ACTIVE] = isActive
                it[Keys.ACTIVE_PLAN_ID] = planId
                it[Keys.PENDING_PURCHASE] = pending
            }
        }
    }

    suspend fun setActiveBedId(bedId: String) {
        withContext(Dispatchers.IO) {
            context.cropTriagePrefs.edit { it[Keys.ACTIVE_BED_ID] = bedId }
        }
    }

    suspend fun setSelectedCropId(cropId: String) {
        withContext(Dispatchers.IO) {
            context.cropTriagePrefs.edit { it[Keys.SELECTED_CROP_ID] = cropId }
        }
    }
}
