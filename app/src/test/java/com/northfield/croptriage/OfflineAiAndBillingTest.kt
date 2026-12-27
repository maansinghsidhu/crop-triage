package com.northfield.croptriage

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.croptriage.data.ai.PlantPathologyAiService
import com.northfield.croptriage.data.billing.BillingProducts
import com.northfield.croptriage.data.billing.BillingUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OfflineAiAndBillingTest {

    @Test
    fun offlineFallbackCoversPowderyMildewBlossomRotMitesAndBlight() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val service = PlantPathologyAiService(app)

        val mildew = service.offlineDeterministicFallback("Zucchini", "white powdery dust on leaves")
        assertTrue(mildew.isOfflineFallback)
        assertTrue(mildew.conditionName.contains("Powdery Mildew"))
        assertEquals(0, mildew.phiDays)

        val rot = service.offlineDeterministicFallback("Roma Tomato", "sunken blossom end rot")
        assertTrue(rot.conditionName.contains("Calcium"))

        val mites = service.offlineDeterministicFallback("Strawberry", "spider mite webbing under leaf")
        assertTrue(mites.conditionName.contains("Spider Mites"))

        val blight = service.offlineDeterministicFallback("Roma Tomato", "dark rings")
        assertTrue(blight.conditionName.contains("Early Blight"))
        assertEquals(1, blight.phiDays)
    }

    @Test
    fun billingFallbackProductsMatchPlayConsoleIds() {
        val products = BillingUiState.defaultFallbackProducts()
        assertTrue(BillingProducts.PRO_MONTHLY in products)
        assertTrue(BillingProducts.PRO_YEARLY in products)
        assertTrue(BillingProducts.PRO_LIFETIME in products)
        assertEquals("$24.99 / yr", products[BillingProducts.PRO_YEARLY]?.formattedPrice)
    }
}
