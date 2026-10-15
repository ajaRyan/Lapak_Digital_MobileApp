package com.example.nusify.features.catalog.presentation

import com.example.nusify.features.catalog.domain.model.Product

data class CatalogUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val products: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val categories: List<String> = listOf("All"),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val errorMessage: String? = null
)

sealed interface CatalogUiIntent {
    data object LoadInitial : CatalogUiIntent
    data object Refresh : CatalogUiIntent
    data class Search(val query: String) : CatalogUiIntent
    data class SelectCategory(val category: String) : CatalogUiIntent
    data class SelectProduct(val id: Long) : CatalogUiIntent
    data object DismissError : CatalogUiIntent
}

sealed interface CatalogUiEffect {
    data class NavigateToDetail(val productId: Long) : CatalogUiEffect
    data class ShowSnackbar(val message: String) : CatalogUiEffect
}
