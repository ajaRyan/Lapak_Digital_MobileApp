package com.example.nusify.features.catalog.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nusify.core.designsystem.components.EmptyView
import com.example.nusify.core.designsystem.components.ErrorView
import com.example.nusify.core.designsystem.components.LoadingView
import com.example.nusify.core.designsystem.components.NusifyButton
import com.example.nusify.core.designsystem.components.NusifyButtonVariant
import com.example.nusify.core.designsystem.components.NusifyTopBar
import com.example.nusify.features.catalog.domain.model.ActiveSubscriptionSummary
import com.example.nusify.features.catalog.domain.model.PackageFeature
import com.example.nusify.features.catalog.domain.model.PlatformFeature
import com.example.nusify.features.catalog.domain.model.SubscriptionPlan

@Composable
fun MainScreen(
    viewModel: CatalogViewModel,
    onNavigateToFeatures: () -> Unit,
    onNavigateToCheckout: (planId: String, durationMonths: Int) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CatalogUiEffect.NavigateToCheckout -> {
                    onNavigateToCheckout(effect.planId, effect.durationMonths)
                }
                is CatalogUiEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    MainContent(
        uiState = uiState,
        onDurationSelect = { viewModel.handleIntent(CatalogUiIntent.SelectDuration(it)) },
        onOrderPlan = { planId ->
            viewModel.handleIntent(CatalogUiIntent.OrderPlan(planId, uiState.selectedDurationMonths))
        },
        onNavigateToFeatures = onNavigateToFeatures,
        onRetryClick = { viewModel.handleIntent(CatalogUiIntent.Refresh) },
        onLogoutClick = onLogoutClick,
        modifier = modifier,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun MainContent(
    uiState: CatalogUiState,
    onDurationSelect: (Int) -> Unit,
    onOrderPlan: (String) -> Unit,
    onNavigateToFeatures: () -> Unit = {},
    onRetryClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            NusifyTopBar(
                title = "NuSify",
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "A",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.subscriptionPlans.isEmpty() -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            (uiState.errorMessage != null && uiState.subscriptionPlans.isEmpty()) -> {
                ErrorView(
                    message = uiState.errorMessage,
                    onRetry = onRetryClick,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            uiState.subscriptionPlans.isEmpty() -> {
                EmptyView(
                    title = "Paket Belum Tersedia",
                    subtitle = "Belum ada paket langganan yang tersedia saat ini.",
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 1. Active Subscription Summary Card
                    uiState.activeSubscription?.let { activeSub ->
                        item {
                            ActiveWebsiteSummarySection(
                                activeSubscription = activeSub,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 2. Hero Header & Commitment Duration Selector
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "Pilih Paket Pengembangan Website",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Dapatkan diskon komitmen durasi hingga 20% untuk layanan pembuatan dan pemeliharaan website profesional.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "PILIHAN DURASI KONTRAK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            DurationSegmentedRow(
                                durations = uiState.supportedDurations,
                                selectedDuration = uiState.selectedDurationMonths,
                                onDurationSelect = onDurationSelect
                            )
                        }
                    }

                    // 3. Subscription Plans List
                    items(uiState.subscriptionPlans, key = { it.id }) { plan ->
                        val priceCalc = uiState.calculatePriceFor(plan)
                        SubscriptionPlanCard(
                            plan = plan,
                            durationMonths = uiState.selectedDurationMonths,
                            basePrice = priceCalc.basePrice,
                            discountPercent = priceCalc.discountPercent,
                            discountAmount = priceCalc.discountAmount,
                            finalPrice = priceCalc.finalPrice,
                            onOrderClick = { onOrderPlan(plan.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    // 4. Platform Value Propositions Teaser & Navigation
                    if (uiState.platformFeatures.isNotEmpty()) {
                        item {
                            PlatformFeaturesTeaserSection(
                                features = uiState.platformFeatures,
                                onNavigateToFeatures = onNavigateToFeatures,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveWebsiteSummarySection(
    activeSubscription: ActiveSubscriptionSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E))
                    )
                    Text(
                        text = "Website Aktif",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Text(
                        text = activeSubscription.subscriptionCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = activeSubscription.domainName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Paket: ${activeSubscription.planName} • Masa aktif tersisa ${activeSubscription.remainingDays} hari",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DurationSegmentedRow(
    durations: List<Int>,
    selectedDuration: Int,
    onDurationSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(durations) { months ->
            val isSelected = months == selectedDuration
            val label = when (months) {
                1 -> "1 Bulan"
                3 -> "3 Bulan (5% Off)"
                6 -> "6 Bulan (10% Off)"
                12 -> "1 Tahun (20% Off)"
                else -> "$months Bulan"
            }

            FilterChip(
                selected = isSelected,
                onClick = { onDurationSelect(months) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
fun SubscriptionPlanCard(
    plan: SubscriptionPlan,
    durationMonths: Int,
    basePrice: Double,
    discountPercent: Double,
    discountAmount: Double,
    finalPrice: Double,
    onOrderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRecommended = plan.isRecommended

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isRecommended) 3.dp else 1.dp),
        border = if (isRecommended) {
            CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.secondary),
                width = 2.dp
            )
        } else {
            CardDefaults.outlinedCardBorder()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header: Plan Title + Recommended Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.planName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (isRecommended) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Paling Populer",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = plan.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pricing Block
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (discountPercent > 0.0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = formatRupiah(basePrice),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = Color(0xFFDCFCE7),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Hemat ${formatRupiah(discountAmount)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF166534),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatRupiah(finalPrice),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (durationMonths == 1) "/ bulan" else "/ $durationMonths bulan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }

                    if (durationMonths > 1) {
                        val monthlyEquivalent = finalPrice / durationMonths
                        Text(
                            text = "Setara ${formatRupiah(monthlyEquivalent)} per bulan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Features Checklist
            Text(
                text = "Fitur Termasuk:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            plan.features.sortedBy { it.displayOrder }.forEach { feature ->
                PlanFeatureItem(feature = feature)
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action Button
            NusifyButton(
                text = "Pesan Sekarang",
                onClick = onOrderClick,
                variant = if (isRecommended) NusifyButtonVariant.Secondary else NusifyButtonVariant.Primary
            )
        }
    }
}

@Composable
fun PlanFeatureItem(
    feature: PackageFeature,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✓",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = feature.featureName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PlatformFeaturesTeaserSection(
    features: List<PlatformFeature>,
    onNavigateToFeatures: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Keunggulan & Fitur Layanan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tersedia ${features.size} kapabilitas ekosistem NuSify mulai dari Web, Android, hingga Mode Offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Highlight preview list
            features.take(3).forEach { feat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = feat.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            NusifyButton(
                text = "Lihat Seluruh Fitur Layanan",
                onClick = onNavigateToFeatures,
                variant = NusifyButtonVariant.Secondary
            )
        }
    }
}

private fun formatRupiah(amount: Double): String {
    val rounded = amount.toLong()
    val str = rounded.toString()
    val formatted = StringBuilder()
    var count = 0
    for (i in str.length - 1 downTo 0) {
        formatted.insert(0, str[i])
        count++
        if (count == 3 && i > 0) {
            formatted.insert(0, '.')
            count = 0
        }
    }
    return "Rp $formatted"
}
