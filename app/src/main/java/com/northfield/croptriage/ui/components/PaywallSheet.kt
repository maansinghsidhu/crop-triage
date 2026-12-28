package com.northfield.croptriage.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.croptriage.R
import com.northfield.croptriage.data.billing.BillingProducts
import com.northfield.croptriage.data.billing.BillingUiState
import com.northfield.croptriage.ui.TriageAction

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallBottomSheet(
    billing: BillingUiState,
    onAction: (TriageAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val activity = LocalActivity.current
    var selectedProductId by remember { mutableStateOf(BillingProducts.PRO_YEARLY) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = stringResource(R.string.paywall_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PaywallFeaturesList()
            PaywallPlansColumn(
                billing = billing,
                selectedProductId = selectedProductId,
                onSelect = { selectedProductId = it },
            )
            PaywallStatusAndActions(
                billing = billing,
                onSubscribe = { activity?.let { onAction(TriageAction.PurchasePro(it, selectedProductId)) } },
                onRestore = { onAction(TriageAction.RestorePurchases) },
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
private fun PaywallFeaturesList() {
    PaywallBullet(stringResource(R.string.paywall_feature_ai))
    PaywallBullet(stringResource(R.string.paywall_feature_pdf))
    PaywallBullet(stringResource(R.string.paywall_feature_beds))
    PaywallBullet(stringResource(R.string.paywall_feature_sync))
}

@Composable
private fun PaywallPlansColumn(
    billing: BillingUiState,
    selectedProductId: String,
    onSelect: (String) -> Unit,
) {
    PlanOptionCard(
        title = stringResource(R.string.paywall_plan_yearly),
        price =
            billing.products[BillingProducts.PRO_YEARLY]?.formattedPrice
                ?: stringResource(R.string.paywall_plan_yearly_price),
        badge = stringResource(R.string.paywall_plan_yearly_badge),
        selected = selectedProductId == BillingProducts.PRO_YEARLY,
        onClick = { onSelect(BillingProducts.PRO_YEARLY) },
        testTag = "plan_yearly",
    )
    PlanOptionCard(
        title = stringResource(R.string.paywall_plan_monthly),
        price =
            billing.products[BillingProducts.PRO_MONTHLY]?.formattedPrice
                ?: stringResource(R.string.paywall_plan_monthly_price),
        badge = null,
        selected = selectedProductId == BillingProducts.PRO_MONTHLY,
        onClick = { onSelect(BillingProducts.PRO_MONTHLY) },
        testTag = "plan_monthly",
    )
    PlanOptionCard(
        title = stringResource(R.string.paywall_plan_lifetime),
        price =
            billing.products[BillingProducts.PRO_LIFETIME]?.formattedPrice
                ?: stringResource(R.string.paywall_plan_lifetime_price),
        badge = null,
        selected = selectedProductId == BillingProducts.PRO_LIFETIME,
        onClick = { onSelect(BillingProducts.PRO_LIFETIME) },
        testTag = "plan_lifetime",
    )
}

@Composable
private fun PaywallStatusAndActions(
    billing: BillingUiState,
    onSubscribe: () -> Unit,
    onRestore: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (billing.isPendingPurchase) {
        Text(
            text = stringResource(R.string.paywall_pending_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
        )
    } else if (!billing.isStoreConnected) {
        Text(
            text = stringResource(R.string.paywall_billing_offline),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Button(
        onClick = onSubscribe,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_paywall_subscribe"),
    ) {
        Text(stringResource(R.string.paywall_btn_subscribe))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        OutlinedButton(
            onClick = onRestore,
            modifier =
                Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_paywall_restore"),
        ) {
            Text(stringResource(R.string.paywall_btn_restore))
        }
        TextButton(
            onClick = onDismiss,
            modifier =
                Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_paywall_close"),
        ) {
            Text(stringResource(R.string.btn_close))
        }
    }
}

@Composable
private fun PaywallBullet(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                )
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color =
                        if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(0.5f)
                        },
                    shape = RoundedCornerShape(14.dp),
                )
                .clickable(onClick = onClick)
                .padding(14.dp)
                .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            if (badge != null) {
                Surface(color = MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Text(text = price, style = MaterialTheme.typography.labelLarge)
    }
}
