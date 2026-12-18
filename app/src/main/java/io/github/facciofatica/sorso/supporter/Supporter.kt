package io.github.facciofatica.sorso.supporter

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import io.github.facciofatica.sorso.BuildConfig
import io.github.facciofatica.sorso.data.SettingsStore
import io.github.facciofatica.sorso.widget.SorsoWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the Sostenitore page shows. */
data class SupporterOffer(
    /** Price from Google Play, already formatted for the phone's currency; null until Play answers. */
    val price: String? = null,
    /** Play knows the product: buying is possible. False for builds not installed from Play. */
    val available: Boolean = false,
    /** A payment is waiting (for example cash at a shop): the unlock comes when it clears. */
    val pending: Boolean = false,
)

/**
 * Sostenitore: one purchase through Google Play, once, forever. No account, no server:
 * Play keeps the receipt, and sorso keeps a copy in its settings so it also works offline.
 */
class Supporter(private val context: Context, private val store: SettingsStore) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _offer = MutableStateFlow(SupporterOffer())
    val offer: StateFlow<SupporterOffer> = _offer.asStateFlow()
    private var details: ProductDetails? = null

    private val client: BillingClient = BillingClient.newBuilder(context)
        .setListener { result, purchases -> if (result.responseCode == BillingResponseCode.OK) handle(purchases.orEmpty(), complete = false) }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    /** Asks Play for the price and for any earlier purchase (also a refund, which takes the extras away). */
    fun refresh() {
        if (client.isReady) {
            query()
            return
        }
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingResponseCode.OK) query()
            }

            override fun onBillingServiceDisconnected() = Unit
        })
    }

    fun buy(activity: Activity) {
        val product = details ?: return
        val offerToken = product.oneTimePurchaseOfferDetails?.offerToken
        val params = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(product)
            .apply { if (offerToken != null) setOfferToken(offerToken) }
            .build()
        client.launchBillingFlow(activity, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(params)).build())
    }

    /**
     * Test copies that are not installed from Play cannot buy. While sorso is not on Play yet,
     * those builds can switch the extras on by hand to try them ([BuildConfig.SUPPORTER_PREVIEW]).
     */
    fun setPreview(on: Boolean) {
        if (!BuildConfig.SUPPORTER_PREVIEW) return
        scope.launch { setSupporter(on) }
    }

    private fun query() {
        val products = listOf(
            QueryProductDetailsParams.Product.newBuilder().setProductId(PRODUCT_ID).setProductType(ProductType.INAPP).build(),
        )
        client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(products).build()) { result, found ->
            val product = found.productDetailsList.firstOrNull()
            details = product
            _offer.update {
                it.copy(
                    price = product?.oneTimePurchaseOfferDetails?.formattedPrice,
                    available = result.responseCode == BillingResponseCode.OK && product != null,
                )
            }
        }
        client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(ProductType.INAPP).build()) { result, purchases ->
            if (result.responseCode == BillingResponseCode.OK) handle(purchases, complete = true)
        }
    }

    /** [complete]: the list is everything Play knows, so a missing purchase means none (or refunded). */
    private fun handle(purchases: List<Purchase>, complete: Boolean) {
        val ours = purchases.filter { PRODUCT_ID in it.products }
        val bought = ours.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        _offer.update { it.copy(pending = bought == null && ours.any { p -> p.purchaseState == Purchase.PurchaseState.PENDING }) }
        if (bought != null) {
            if (!bought.isAcknowledged) {
                // Unacknowledged purchases are refunded by Play after three days.
                client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(bought.purchaseToken).build()) { }
            }
            scope.launch { setSupporter(true) }
        } else if (complete && _offer.value.available) {
            // Only when this copy can buy from Play: a test copy keeps what was switched on by hand.
            scope.launch { setSupporter(false) }
        }
    }

    private suspend fun setSupporter(on: Boolean) {
        if (store.current().supporter == on) return
        store.update { it.copy(supporter = on) }
        AppIcons.apply(context, store.current().effectiveIcon)
        SorsoWidgets.refresh(context)
    }

    companion object {
        /** The one-time product to create in Play Console (Monetize › In-app products). */
        const val PRODUCT_ID = "sostenitore"
    }
}
