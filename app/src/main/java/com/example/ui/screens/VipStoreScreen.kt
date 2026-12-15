package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.DiamondPack
import com.example.domain.VipPlan
import com.example.domain.ZabangahCatalog
import com.example.ui.ZabangahUiState
import com.example.ui.theme.DiamondCyan
import com.example.util.PersianUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VipStoreScreen(
    uiState: ZabangahUiState,
    billingStatusFa: String,
    rewardedAdStatusFa: String,
    onAttemptVipPurchase: (VipPlan) -> Unit,
    onAttemptDiamondPurchase: (DiamondPack) -> Unit,
    onRestorePurchases: () -> Unit,
    onAttemptRewardedAd: () -> Unit,
    onBack: () -> Unit
) {
    val usePersian = uiState.prefs.usePersianDigits

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("اشتراک ویژه (VIP) و الماس") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("vip_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(billingStatusFa, style = MaterialTheme.typography.bodySmall)
                            Text(rewardedAdStatusFa, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("مقایسه امکانات رایگان و ویژه", style = MaterialTheme.typography.titleMedium)
                        FeatureLine("واحدهای ۱ و ۲ هر سطح (A1–C2) + تمرین روزانه + مرور هوشمند SM-2", "رایگان")
                        FeatureLine("تمام ۵ واحد هر سطح، تحلیل تلفظ پیشرفته، گزارش تفکیکی و برنامه شخصی", "VIP")
                        OutlinedButton(
                            onClick = onAttemptRewardedAd,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vip_rewarded_ad_btn")
                        ) {
                            Text("بررسی تبلیغ پاداش‌دار (+۱۵ الماس)")
                        }
                    }
                }
            }

            item {
                Text("طرح‌های اشتراک ویژه", style = MaterialTheme.typography.titleMedium)
            }

            items(ZabangahCatalog.vipPlans, key = { it.id }) { plan ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (plan.badgeFa != null) 1.5.dp else 1.dp,
                        color = if (plan.badgeFa != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (plan.badgeFa != null) {
                            Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                                Text(
                                    text = plan.badgeFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(plan.titleFa, style = MaterialTheme.typography.titleMedium)
                            Text(plan.priceTomanFormatted, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Text(plan.descriptionFa, style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = { onAttemptVipPurchase(plan) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("buy_plan_${plan.id}")
                        ) {
                            Text("پرداخت از طریق فروشگاه")
                        }
                    }
                }
            }

            item {
                Text("بسته‌های الماس", style = MaterialTheme.typography.titleMedium)
            }

            items(ZabangahCatalog.diamondPacks, key = { it.id }) { pack ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Diamond, contentDescription = null, tint = DiamondCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("${PersianUtils.formatInt(pack.amount, usePersian)} الماس", style = MaterialTheme.typography.titleSmall)
                                Text(pack.priceTomanFormatted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        OutlinedButton(onClick = { onAttemptDiamondPurchase(pack) }) {
                            Text("خرید")
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vip_restore_btn")
                ) {
                    Text("بازیابی خریدهای قبلی")
                }
            }
        }
    }
}

@Composable
private fun FeatureLine(textFa: String, tier: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(6.dp))
        Text("$tier: $textFa", style = MaterialTheme.typography.bodySmall)
    }
}
