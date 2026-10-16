package com.example.nusify

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.nusify.core.designsystem.theme.NusifyTheme
import com.example.nusify.features.auth.presentation.AuthUiState
import com.example.nusify.features.auth.presentation.LoginContent
import com.example.nusify.features.catalog.domain.model.Product
import com.example.nusify.features.catalog.presentation.CatalogUiState
import com.example.nusify.features.catalog.presentation.MainContent

private val sampleProducts = listOf(
    Product(
        id = 1L,
        title = "Fjallraven Backpack Fits 15 Laptops",
        price = 109.95,
        description = "Your perfect pack for everyday use and walks in the forest. Stash your laptop in the padded sleeve.",
        category = "men's clothing",
        imageUrl = "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_.jpg",
        rating = 3.9,
        reviewCount = 120,
    ),
    Product(
        id = 2L,
        title = "Mens Casual Premium Slim Fit T-Shirts",
        price = 22.3,
        description = "Slim-fitting style, contrast raglan long sleeve, three-button henley placket, lightweight and soft fabric.",
        category = "men's clothing",
        imageUrl = "https://fakestoreapi.com/img/71-3HjGNDUL._AC_SY879._SX._UX._SY._UT_.jpg",
        rating = 4.1,
        reviewCount = 259,
    ),
    Product(
        id = 3L,
        title = "Mens Cotton Jacket",
        price = 55.99,
        description = "Great outerwear jackets for Spring/Autumn/Winter, suitable for working, hiking, camping.",
        category = "men's clothing",
        imageUrl = "https://fakestoreapi.com/img/71li-ujtlUL._AC_UX679_.jpg",
        rating = 4.7,
        reviewCount = 500,
    ),
    Product(
        id = 4L,
        title = "Mens Casual Slim Fit",
        price = 15.99,
        description = "The color could be slightly different between on the screen and in practice.",
        category = "men's clothing",
        imageUrl = "https://fakestoreapi.com/img/71YXzeOuslL._AC_UY879_.jpg",
        rating = 2.1,
        reviewCount = 430,
    ),
)

private val sampleCategories = listOf("All", "electronics", "jewelery", "men's clothing", "women's clothing")

// Login Screen Previews

@Preview(name = "Login Screen - Light", showBackground = true)
@Composable
fun LoginScreenPreview() {
    NusifyTheme(darkTheme = false) {
        LoginContent(
            uiState = AuthUiState(),
            onSignInClick = {},
        )
    }
}

@Preview(name = "Login Screen - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun LoginScreenDarkPreview() {
    NusifyTheme(darkTheme = true) {
        LoginContent(
            uiState = AuthUiState(),
            onSignInClick = {},
        )
    }
}

@Preview(name = "Login Screen - Loading", showBackground = true)
@Composable
fun LoginScreenLoadingPreview() {
    NusifyTheme(darkTheme = false) {
        LoginContent(
            uiState = AuthUiState(isLoading = true),
            onSignInClick = {},
        )
    }
}

// Catalog Screen Previews

// Main Screen Previews

@Preview(name = "Main Screen - Light", showBackground = true)
@Composable
fun MainScreenPreview() {
    NusifyTheme(darkTheme = false) {
        MainContent(
            uiState = CatalogUiState(
                activeSubscription = com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource.dummyActiveSubscription,
                subscriptionPlans = com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource.subscriptionPlans,
                platformFeatures = com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource.platformFeatures,
                selectedDurationMonths = 1
            ),
            onDurationSelect = {},
            onOrderPlan = {},
            onNavigateToFeatures = {},
            onRetryClick = {},
            onLogoutClick = {}
        )
    }
}

@Preview(name = "Main Screen - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun MainScreenDarkPreview() {
    NusifyTheme(darkTheme = true) {
        MainContent(
            uiState = CatalogUiState(
                activeSubscription = com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource.dummyActiveSubscription,
                subscriptionPlans = com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource.subscriptionPlans,
                platformFeatures = com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource.platformFeatures,
                selectedDurationMonths = 12
            ),
            onDurationSelect = {},
            onOrderPlan = {},
            onNavigateToFeatures = {},
            onRetryClick = {},
            onLogoutClick = {}
        )
    }
}

@Preview(name = "Main Screen - Loading", showBackground = true)
@Composable
fun MainScreenLoadingPreview() {
    NusifyTheme(darkTheme = false) {
        MainContent(
            uiState = CatalogUiState(
                isLoading = true,
                subscriptionPlans = emptyList()
            ),
            onDurationSelect = {},
            onOrderPlan = {},
            onNavigateToFeatures = {},
            onRetryClick = {},
            onLogoutClick = {}
        )
    }
}

@Preview(name = "Main Screen - Empty", showBackground = true)
@Composable
fun MainScreenEmptyPreview() {
    NusifyTheme(darkTheme = false) {
        MainContent(
            uiState = CatalogUiState(
                subscriptionPlans = emptyList()
            ),
            onDurationSelect = {},
            onOrderPlan = {},
            onNavigateToFeatures = {},
            onRetryClick = {},
            onLogoutClick = {}
        )
    }
}

@Preview(name = "Main Screen - Error", showBackground = true)
@Composable
fun MainScreenErrorPreview() {
    NusifyTheme(darkTheme = false) {
        MainContent(
            uiState = CatalogUiState(
                errorMessage = "Gagal memuat paket langganan. Periksa koneksi internet Anda.",
                subscriptionPlans = emptyList()
            ),
            onDurationSelect = {},
            onOrderPlan = {},
            onNavigateToFeatures = {},
            onRetryClick = {},
            onLogoutClick = {}
        )
    }
}
