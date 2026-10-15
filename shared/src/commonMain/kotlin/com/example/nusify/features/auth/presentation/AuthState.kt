package com.example.nusify.features.auth.presentation

import com.example.nusify.features.auth.domain.model.UserProfile

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: UserProfile? = null,
    val isAuthenticated: Boolean = false,
    val errorMessage: String? = null
)

sealed interface AuthUiIntent {
    data object SignInWithGoogle : AuthUiIntent
    data object SignOut : AuthUiIntent
    data object DismissError : AuthUiIntent
    data object RestoreSession : AuthUiIntent
}

sealed interface AuthUiEffect {
    data object NavigateToCatalog : AuthUiEffect
    data class ShowSnackbar(val message: String) : AuthUiEffect
}
