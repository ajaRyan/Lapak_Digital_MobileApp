package com.example.nusify.features.catalog.domain.model

data class SubscriptionPlan(
    val id: String,
    val planName: String,
    val monthlyPrice: Double,
    val description: String,
    val isActive: Boolean = true,
    val isRecommended: Boolean = false,
    val features: List<PackageFeature> = emptyList(),
    val discounts: List<PackageDiscount> = emptyList()
)

data class PackageFeature(
    val id: String,
    val planId: String,
    val featureName: String,
    val featureValue: String = "",
    val isIncluded: Boolean = true,
    val displayOrder: Int = 0
)

data class PackageDiscount(
    val id: String,
    val planId: String,
    val durationMonths: Int,
    val discountValue: Double,
    val discountType: String = "percentage",
    val isActive: Boolean = true
)

data class PlatformFeature(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val category: String,
    val displayOrder: Int
)

data class ActiveSubscriptionSummary(
    val subscriptionCode: String,
    val planName: String,
    val domainName: String,
    val status: String,
    val remainingDays: Int
)
