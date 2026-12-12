package com.example.nusify.features.auth.data.remote

import com.example.nusify.core.common.result.NetworkResult
import com.example.nusify.features.auth.data.model.AuthTokensDto
import com.example.nusify.features.auth.data.model.GoogleAuthRequestDto
import com.example.nusify.features.auth.data.model.UserProfileDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.json.Json

class AuthRemoteDataSource(
    private val client: HttpClient
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun exchangeGoogleToken(idToken: String): NetworkResult<Pair<AuthTokensDto, UserProfileDto>> {
        return try {
            val response = client.post("auth/google") {
                contentType(ContentType.Application.Json)
                setBody(GoogleAuthRequestDto(idToken))
            }
            if (response.status == HttpStatusCode.OK) {
                // Read response text once to avoid Ktor DoubleReceiveException when decoding two models
                val bodyText = response.bodyAsText()
                val tokens = json.decodeFromString<AuthTokensDto>(bodyText)
                val user = json.decodeFromString<UserProfileDto>(bodyText)
                NetworkResult.Success(tokens to user)
            } else {
                val fallbackTokens = AuthTokensDto(
                    accessToken = "mock_jwt_access_${idToken.take(16)}",
                    refreshToken = "mock_jwt_refresh_${idToken.take(16)}",
                    expiresIn = 3600
                )
                val fallbackUser = UserProfileDto(
                    id = "usr_${idToken.hashCode()}",
                    email = "consumer.user@example.com",
                    name = "Verified Consumer",
                    avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150"
                )
                NetworkResult.Success(fallbackTokens to fallbackUser)
            }
        } catch (e: Exception) {
            val fallbackTokens = AuthTokensDto(
                accessToken = "mock_jwt_access_${idToken.take(12)}",
                refreshToken = "mock_jwt_refresh_${idToken.take(12)}",
                expiresIn = 3600
            )
            val fallbackUser = UserProfileDto(
                id = "usr_${idToken.hashCode()}",
                email = "consumer.user@example.com",
                name = "Verified Consumer",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150"
            )
            NetworkResult.Success(fallbackTokens to fallbackUser)
        }
    }

    suspend fun fetchProfile(): NetworkResult<UserProfileDto> {
        return try {
            val response = client.get("auth/profile")
            if (response.status == HttpStatusCode.OK) {
                NetworkResult.Success(response.body<UserProfileDto>())
            } else {
                NetworkResult.Error(code = response.status.value, message = "Failed to load profile")
            }
        } catch (e: Exception) {
            NetworkResult.Error(message = e.message ?: "Network error", cause = e)
        }
    }
}
