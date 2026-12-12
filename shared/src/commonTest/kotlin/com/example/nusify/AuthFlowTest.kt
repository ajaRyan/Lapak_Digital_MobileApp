package com.example.nusify

import com.example.nusify.core.common.dispatcher.AppDispatchers
import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.core.config.AppConfig
import com.example.nusify.core.network.TokenManager
import com.example.nusify.features.auth.data.remote.AuthRemoteDataSource
import com.example.nusify.features.auth.data.repository.AuthRepositoryImpl
import com.example.nusify.features.auth.domain.usecase.GetCurrentSessionUseCase
import com.example.nusify.features.auth.domain.usecase.LoginWithGoogleUseCase
import com.example.nusify.features.auth.domain.usecase.LogoutUseCase
import com.example.nusify.features.auth.presentation.AuthUiIntent
import com.example.nusify.features.auth.presentation.AuthViewModel
import com.example.nusify.features.auth.presentation.GoogleAuthLauncher
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthFlowTest {

    @Test
    fun appConfig_distinguishesPlaceholderFromConfiguredGoogleClientId() {
        AppConfig.configure(
            baseUrl = "https://fakestoreapi.com/",
            googleServerClientId = AppConfig.DEFAULT_GOOGLE_CLIENT_ID_PLACEHOLDER
        )
        assertEquals("https://fakestoreapi.com", AppConfig.baseUrl)
        assertFalse(AppConfig.isGoogleSignInConfigured())

        AppConfig.configure(googleServerClientId = "custom-client.apps.googleusercontent.com")
        assertTrue(AppConfig.isGoogleSignInConfigured())

        // Reset back to default placeholder
        AppConfig.configure(
            baseUrl = AppConfig.DEFAULT_BASE_URL,
            googleServerClientId = AppConfig.DEFAULT_GOOGLE_CLIENT_ID_PLACEHOLDER
        )
    }

    @Test
    fun loginWithGoogleUseCase_rejectsBlankTokenBeforeCallingRepository() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val storage = InMemoryKeyValueStorage()
        val client = HttpClient(MockEngine { respond("{}", HttpStatusCode.InternalServerError) })
        val repo = AuthRepositoryImpl(
            remoteDataSource = AuthRemoteDataSource(client),
            tokenManager = TokenManager(storage),
            secureStorage = storage,
            dispatchers = AppDispatchers(io = testDispatcher, default = testDispatcher, main = testDispatcher)
        )
        val useCase = LoginWithGoogleUseCase(repo)

        val result = useCase("   ")
        val error = assertIs<NetworkResult.Error>(result)
        assertEquals("Invalid Google ID token", error.message)
    }

    @Test
    fun authViewModel_signsInRestoresAndLogsOutSession() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        try {
            val storage = InMemoryKeyValueStorage()
            val tokenManager = TokenManager(storage)
            val client = HttpClient(MockEngine {
                respond(
                    content = """{"accessToken":"jwt-access","refreshToken":"jwt-refresh","id":"usr-42","email":"ryan@example.com","name":"Ryan"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }) {
                install(ContentNegotiation) {
                    json(Json { ignoreUnknownKeys = true })
                }
            }

            val dispatchers = AppDispatchers(io = testDispatcher, default = testDispatcher, main = testDispatcher)
            val repo = AuthRepositoryImpl(
                remoteDataSource = AuthRemoteDataSource(client),
                tokenManager = tokenManager,
                secureStorage = storage,
                dispatchers = dispatchers
            )
            val viewModel = AuthViewModel(
                loginWithGoogleUseCase = LoginWithGoogleUseCase(repo),
                logoutUseCase = LogoutUseCase(repo),
                getCurrentSessionUseCase = GetCurrentSessionUseCase(repo),
                googleAuthLauncher = object : GoogleAuthLauncher {
                    override suspend fun launchSignIn(): Result<String> = Result.success("google-id-token-xyz")
                }
            )

            assertFalse(viewModel.uiState.value.isAuthenticated)

            viewModel.handleIntent(AuthUiIntent.SignInWithGoogle)
            viewModel.uiState.first { it.isAuthenticated }
            assertTrue(viewModel.uiState.value.isAuthenticated)
            assertEquals("Ryan", viewModel.uiState.value.user?.name)
            assertEquals("jwt-access", tokenManager.getAccessToken())

            // Re-creating repository restores persisted user session cleanly
            val secondTokenManager = TokenManager(storage)
            val restoredRepo = AuthRepositoryImpl(
                remoteDataSource = AuthRemoteDataSource(client),
                tokenManager = secondTokenManager,
                secureStorage = storage,
                dispatchers = dispatchers
            )
            assertTrue(restoredRepo.restoreSession())
            assertEquals("ryan@example.com", restoredRepo.sessionState.value.user?.email)

            viewModel.handleIntent(AuthUiIntent.SignOut)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isAuthenticated)
            assertFalse(tokenManager.hasValidToken.value)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
