package com.example.nusify.features.catalog.presentation

import com.example.nusify.features.catalog.domain.model.ActiveSubscriptionSummary
import com.example.nusify.features.catalog.domain.model.PlatformFeature
import com.example.nusify.features.catalog.domain.model.SubscriptionPlan

data class CalculatedPrice(
    val basePrice: Double,
    val discountPercent: Double,
    val discountAmount: Double,
    val finalPrice: Double
)

data class CatalogUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val activeSubscription: ActiveSubscriptionSummary? = null,
    val subscriptionPlans: List<SubscriptionPlan> = emptyList(),
    val platformFeatures: List<PlatformFeature> = emptyList(),
    val selectedDurationMonths: Int = 1,
    val supportedDurations: List<Int> = listOf(1, 3, 6, 12),
    val errorMessage: String? = null
) {
    fun calculatePriceFor(plan: SubscriptionPlan): CalculatedPrice {
        val basePrice = plan.monthlyPrice * selectedDurationMonths
        val discount = plan.discounts.find { it.durationMonths == selectedDurationMonths }
        val discountPercent = if (selectedDurationMonths > 1) (discount?.discountValue ?: 0.0) else 0.0
        val discountAmount = (basePrice * discountPercent) / 100.0
        val finalPrice = basePrice - discountAmount

        return CalculatedPrice(
            basePrice = basePrice,
            discountPercent = discountPercent,
            discountAmount = discountAmount,
            finalPrice = finalPrice
        )
    }
}

sealed interface CatalogUiIntent {
    data object LoadInitial : CatalogUiIntent
    data object Refresh : CatalogUiIntent
    data class SelectDuration(val months: Int) : CatalogUiIntent
    data class OrderPlan(val planId: String, val durationMonths: Int) : CatalogUiIntent
    data object DismissError : CatalogUiIntent
}

sealed interface CatalogUiEffect {
    data class NavigateToCheckout(val planId: String, val durationMonths: Int) : CatalogUiEffect
    data class ShowSnackbar(val message: String) : CatalogUiEffect
}
