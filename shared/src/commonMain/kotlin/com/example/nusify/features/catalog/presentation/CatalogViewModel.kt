package com.example.nusify.features.catalog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.catalog.domain.model.Product
import com.example.nusify.features.catalog.domain.usecase.GetCategoriesUseCase
import com.example.nusify.features.catalog.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private val _effectChannel = Channel<CatalogUiEffect>(Channel.BUFFERED)
    val effects: Flow<CatalogUiEffect> = _effectChannel.receiveAsFlow()

    init {
        handleIntent(CatalogUiIntent.LoadInitial)
    }

    fun handleIntent(intent: CatalogUiIntent) {
        when (intent) {
            is CatalogUiIntent.LoadInitial -> loadInitial()
            is CatalogUiIntent.Refresh -> refresh()
            is CatalogUiIntent.Search -> onSearch(intent.query)
            is CatalogUiIntent.SelectCategory -> onCategorySelected(intent.category)
            is CatalogUiIntent.SelectProduct -> onProductSelected(intent.id)
            is CatalogUiIntent.DismissError -> dismissError()
        }
    }

    private fun loadInitial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            loadCategories()
            fetchProducts(category = _uiState.value.selectedCategory, isRefresh = false)
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            fetchProducts(category = _uiState.value.selectedCategory, isRefresh = true)
        }
    }

    private suspend fun loadCategories() {
        when (val result = getCategoriesUseCase()) {
            is NetworkResult.Success -> {
                _uiState.update { it.copy(categories = result.data) }
            }
            is NetworkResult.Error -> Unit
            is NetworkResult.Loading -> Unit
        }
    }

    private suspend fun fetchProducts(category: String, isRefresh: Boolean) {
        val targetCategory = if (category == "All") null else category
        when (val result = getProductsUseCase(targetCategory)) {
            is NetworkResult.Success -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        products = result.data,
                        filteredProducts = filterList(result.data, it.searchQuery)
                    )
                }
            }
            is NetworkResult.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.message
                    )
                }
                _effectChannel.send(CatalogUiEffect.ShowSnackbar(result.message))
            }
            is NetworkResult.Loading -> Unit
        }
    }

    private fun onSearch(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredProducts = filterList(current.products, query)
            )
        }
    }

    private fun onCategorySelected(category: String) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.update { it.copy(selectedCategory = category, isLoading = true) }
        viewModelScope.launch {
            fetchProducts(category = category, isRefresh = false)
        }
    }

    private fun onProductSelected(id: Long) {
        viewModelScope.launch {
            _effectChannel.send(CatalogUiEffect.NavigateToDetail(id))
        }
    }

    private fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun filterList(list: List<Product>, query: String): List<Product> {
        if (query.isBlank()) return list
        val trimmed = query.trim().lowercase()
        return list.filter {
            it.title.lowercase().contains(trimmed) || it.description.lowercase().contains(trimmed)
        }
    }
}
