package com.example.nusify.features.catalog.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nusify.core.designsystem.components.ErrorView
import com.example.nusify.core.designsystem.components.NusifyButton
import com.example.nusify.core.designsystem.components.NusifyTopBar
import com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource

@Composable
fun CheckoutSummaryScreen(
    planId: String,
    durationMonths: Int,
    onBackClick: () -> Unit,
    onOrderConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plan = remember(planId) {
        StaticSubscriptionDataSource.subscriptionPlans.find { it.id == planId }
    }
    val pricing = remember(plan, durationMonths) {
        plan?.let { CatalogUiState(selectedDurationMonths = durationMonths).calculatePriceFor(it) }
    }
    var desiredDomain by remember { mutableStateOf("") }
    var submittedMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            NusifyTopBar(
                title = "Ringkasan Pesanan",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (plan == null || pricing == null) {
            ErrorView(
                message = "Paket tidak ditemukan.",
                onRetry = onBackClick,
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = plan.planName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Durasi berlangganan: $durationMonths bulan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    SummaryRow("Subtotal ($durationMonths bln)", formatIdr(pricing.basePrice))
                    if (pricing.discountPercent > 0) {
                        SummaryRow(
                            "Diskon (${pricing.discountPercent.toInt()}%)",
                            "-${formatIdr(pricing.discountAmount)}"
                        )
                    }
                    HorizontalDivider()
                    SummaryRow(
                        label = "Total Estimasi",
                        value = formatIdr(pricing.finalPrice),
                        emphasize = true
                    )
                }
            }

            OutlinedTextField(
                value = desiredDomain,
                onValueChange = { desiredDomain = it },
                label = { Text("Nama Domain yang Diinginkan") },
                placeholder = { Text("contoh: tokosaya.id") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            submittedMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            NusifyButton(
                text = if (submittedMessage == null) "Konfirmasi Pesanan (Demo)" else "Kembali ke Beranda",
                onClick = {
                    if (submittedMessage == null) {
                        val domainLabel = desiredDomain.ifBlank { "domain-baru.id" }
                        submittedMessage =
                            "Permintaan paket ${plan.planName} ($durationMonths bln) untuk $domainLabel dicatat dalam mode demo lokal."
                    } else {
                        onOrderConfirmed()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasize: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatIdr(amount: Double): String {
    val raw = amount.toLong().toString()
    val formatted = raw.reversed().chunked(3).joinToString(".").reversed()
    return "Rp $formatted"
}
