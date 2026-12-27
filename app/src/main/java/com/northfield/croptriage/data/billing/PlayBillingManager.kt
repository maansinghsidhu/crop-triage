package com.northfield.croptriage.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.croptriage.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object BillingProducts {
    const val PRO_MONTHLY = "croptriage_pro_monthly"
    const val PRO_YEARLY = "croptriage_pro_yearly"
    const val PRO_LIFETIME = "croptriage_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

data class BillingProductInfo(
    val productId: String,
    val formattedPrice: String,
    val isSubscription: Boolean,
    val productDetails: ProductDetails? = null,
)

data class BillingUiState(
    val isStoreConnected: Boolean = false,
    val isBusy: Boolean = false,
    val isPlayProActive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val activePlanId: String = "",
    val statusNote: String = "",
    val products: Map<String, BillingProductInfo> = defaultFallbackProducts(),
) {
    companion object {
        fun defaultFallbackProducts(): Map<String, BillingProductInfo> = mapOf(
            BillingProducts.PRO_YEARLY to BillingProductInfo(
                productId = BillingProducts.PRO_YEARLY,
                formattedPrice = "$24.99 / yr",
                isSubscription = true,
            ),
            BillingProducts.PRO_MONTHLY to BillingProductInfo(
                productId = BillingProducts.PRO_MONTHLY,
                formattedPrice = "$3.99 / mo",
                isSubscription = true,
            ),
            BillingProducts.PRO_LIFETIME to BillingProductInfo(
                productId = BillingProducts.PRO_LIFETIME,
                formattedPrice = "$49.99",
                isSubscription = false,
            ),
        )
    }
}

class PlayBillingManager(
    context: Context,
    private val preferencesRepository: UserPreferencesRepository,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val stateFlow = MutableStateFlow(BillingUiState())
    val billingState: StateFlow<BillingUiState> = stateFlow.asStateFlow()

    private val billingClient: BillingClient? = runCatching {
        val pendingParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .build()
        BillingClient.newBuilder(context.applicationContext)
            .setListener(this)
            .enablePendingPurchases(pendingParams)
            .enableAutoServiceReconnection()
            .build()
    }.getOrNull()

    fun startConnectionAndSync() {
        val client = billingClient ?: return
        if (client.isReady) {
            scope.launch { refreshAll() }
            return
        }
        client.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    val connected = result.responseCode == BillingClient.BillingResponseCode.OK
                    stateFlow.value = stateFlow.value.copy(
                        isStoreConnected = connected,
                        statusNote = if (connected) "" else result.debugMessage,
                    )
                    if (connected) {
                        scope.launch { refreshAll() }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    stateFlow.value = stateFlow.value.copy(isStoreConnected = false)
                }
            },
        )
    }

    fun refreshOnResume() {
        val client = billingClient ?: return
        if (!client.isReady) {
            startConnectionAndSync()
            return
        }
        scope.launch { refreshPurchases() }
    }

    fun restorePurchases() {
        val client = billingClient
        if (client == null || !client.isReady) {
            stateFlow.value = stateFlow.value.copy(
                statusNote = "Google Play Billing unavailable in offline environment.",
            )
            startConnectionAndSync()
            return
        }
        scope.launch {
            stateFlow.value = stateFlow.value.copy(isBusy = true)
            refreshPurchases()
            stateFlow.value = stateFlow.value.copy(isBusy = false)
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val client = billingClient
        val info = stateFlow.value.products[productId]
        val details = info?.productDetails
        if (client == null || !client.isReady || details == null) {
            stateFlow.value = stateFlow.value.copy(
                statusNote = "Play Store catalog not connected on this device.",
            )
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (info.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                stateFlow.value = stateFlow.value.copy(statusNote = "No active subscription offer.")
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        client.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch { processPurchases(purchases.orEmpty()) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                stateFlow.value = stateFlow.value.copy(statusNote = "Purchase canceled.")
            }
            else -> {
                stateFlow.value = stateFlow.value.copy(statusNote = result.debugMessage)
            }
        }
    }

    private suspend fun refreshAll() {
        queryCatalog()
        refreshPurchases()
    }

    private suspend fun queryCatalog() {
        val subs = queryProductGroup(BillingProducts.subscriptionIds, BillingClient.ProductType.SUBS)
        val inApp = queryProductGroup(BillingProducts.inAppIds, BillingClient.ProductType.INAPP)
        val merged = stateFlow.value.products.toMutableMap()
        subs.forEach { details ->
            val price = details.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
                ?: merged[details.productId]?.formattedPrice.orEmpty()
            merged[details.productId] = BillingProductInfo(
                productId = details.productId,
                formattedPrice = price,
                isSubscription = true,
                productDetails = details,
            )
        }
        inApp.forEach { details ->
            val price = details.oneTimePurchaseOfferDetails?.formattedPrice
                ?: merged[details.productId]?.formattedPrice.orEmpty()
            merged[details.productId] = BillingProductInfo(
                productId = details.productId,
                formattedPrice = price,
                isSubscription = false,
                productDetails = details,
            )
        }
        stateFlow.value = stateFlow.value.copy(products = merged)
    }

    private suspend fun queryProductGroup(
        ids: List<String>,
        productType: String,
    ): List<ProductDetails> = suspendCancellableCoroutine { cont ->
        val client = billingClient ?: run {
            cont.resume(emptyList())
            return@suspendCancellableCoroutine
        }
        val products = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        client.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                cont.resume(queryResult.productDetailsList)
            } else {
                cont.resume(emptyList())
            }
        }
    }

    private suspend fun refreshPurchases() {
        val subs = queryPurchasesGroup(BillingClient.ProductType.SUBS)
        val inApp = queryPurchasesGroup(BillingClient.ProductType.INAPP)
        processPurchases(subs + inApp)
    }

    private suspend fun queryPurchasesGroup(productType: String): List<Purchase> =
        suspendCancellableCoroutine { cont ->
            val client = billingClient ?: run {
                cont.resume(emptyList())
                return@suspendCancellableCoroutine
            }
            val params = QueryPurchasesParams.newBuilder().setProductType(productType).build()
            client.queryPurchasesAsync(params) { result, list ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    cont.resume(list)
                } else {
                    cont.resume(emptyList())
                }
            }
        }

    private suspend fun processPurchases(purchases: List<Purchase>) {
        var activePro = false
        var pending = false
        var activePlan = ""

        for (purchase in purchases) {
            val matchesPro = purchase.products.any {
                it == BillingProducts.PRO_MONTHLY ||
                    it == BillingProducts.PRO_YEARLY ||
                    it == BillingProducts.PRO_LIFETIME
            }
            if (!matchesPro) continue

            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    activePro = true
                    activePlan = purchase.products.firstOrNull().orEmpty()
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase.purchaseToken)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
                else -> Unit
            }
        }

        preferencesRepository.setPlayEntitlement(
            isActive = activePro,
            planId = activePlan,
            pending = pending,
        )
        stateFlow.value = stateFlow.value.copy(
            isPlayProActive = activePro,
            isPendingPurchase = pending,
            activePlanId = activePlan,
        )
    }

    private suspend fun acknowledgePurchase(purchaseToken: String) =
        suspendCancellableCoroutine { cont ->
            val client = billingClient ?: run {
                cont.resume(Unit)
                return@suspendCancellableCoroutine
            }
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchaseToken)
                .build()
            client.acknowledgePurchase(params) { cont.resume(Unit) }
        }
}
