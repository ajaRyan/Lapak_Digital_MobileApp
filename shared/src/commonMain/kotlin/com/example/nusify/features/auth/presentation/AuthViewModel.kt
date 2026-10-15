package com.example.nusify.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.auth.domain.usecase.GetCurrentSessionUseCase
import com.example.nusify.features.auth.domain.usecase.LoginWithGoogleUseCase
import com.example.nusify.features.auth.domain.usecase.LogoutUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val loginWithGoogleUseCase: LoginWithGoogleUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getCurrentSessionUseCase: GetCurrentSessionUseCase,
    private val googleAuthLauncher: GoogleAuthLauncher
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _effectChannel = Channel<AuthUiEffect>(Channel.BUFFERED)
    val effects: Flow<AuthUiEffect> = _effectChannel.receiveAsFlow()

    init {
        observeSession()
        handleIntent(AuthUiIntent.RestoreSession)
    }

    fun handleIntent(intent: AuthUiIntent) {
        when (intent) {
            is AuthUiIntent.SignInWithGoogle -> signInWithGoogle()
            is AuthUiIntent.SignOut -> signOut()
            is AuthUiIntent.DismissError -> dismissError()
            is AuthUiIntent.RestoreSession -> restoreSession()
        }
    }

    private fun observeSession() {
        viewModelScope.launch {
            getCurrentSessionUseCase().collect { session ->
                _uiState.update {
                    it.copy(
                        user = session.user,
                        isAuthenticated = session.isAuthenticated
                    )
                }
            }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            getCurrentSessionUseCase.restore()
        }
    }

    private fun signInWithGoogle() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val launcherResult = googleAuthLauncher.launchSignIn()
            launcherResult.fold(
                onSuccess = { idToken ->
                    when (val result = loginWithGoogleUseCase(idToken)) {
                        is NetworkResult.Success -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    user = result.data,
                                    isAuthenticated = true
                                )
                            }
                            _effectChannel.send(AuthUiEffect.NavigateToCatalog)
                        }
                        is NetworkResult.Error -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = result.message
                                )
                            }
                            _effectChannel.send(AuthUiEffect.ShowSnackbar(result.message))
                        }
                        is NetworkResult.Loading -> Unit
                    }
                },
                onFailure = { error ->
                    val msg = error.message ?: "Google Sign-In failed"
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                    _effectChannel.send(AuthUiEffect.ShowSnackbar(msg))
                }
            )
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            logoutUseCase()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    user = null,
                    isAuthenticated = false
                )
            }
        }
    }

    private fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
