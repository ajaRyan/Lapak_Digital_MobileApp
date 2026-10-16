package com.example.nusify.features.catalog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusify.features.catalog.data.local.StaticSubscriptionDataSource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatalogViewModel : ViewModel() {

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
            is CatalogUiIntent.SelectDuration -> selectDuration(intent.months)
            is CatalogUiIntent.OrderPlan -> orderPlan(intent.planId, intent.durationMonths)
            is CatalogUiIntent.DismissError -> dismissError()
        }
    }

    private fun loadInitial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // Static local mock for current development phase
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    activeSubscription = StaticSubscriptionDataSource.dummyActiveSubscription,
                    subscriptionPlans = StaticSubscriptionDataSource.subscriptionPlans,
                    platformFeatures = StaticSubscriptionDataSource.platformFeatures,
                    supportedDurations = StaticSubscriptionDataSource.supportedDurations,
                    selectedDurationMonths = 1
                )
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    activeSubscription = StaticSubscriptionDataSource.dummyActiveSubscription,
                    subscriptionPlans = StaticSubscriptionDataSource.subscriptionPlans,
                    platformFeatures = StaticSubscriptionDataSource.platformFeatures,
                    supportedDurations = StaticSubscriptionDataSource.supportedDurations
                )
            }
        }
    }

    private fun selectDuration(months: Int) {
        _uiState.update { it.copy(selectedDurationMonths = months) }
    }

    private fun orderPlan(planId: String, durationMonths: Int) {
        viewModelScope.launch {
            _effectChannel.send(CatalogUiEffect.NavigateToCheckout(planId, durationMonths))
        }
    }

    private fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
