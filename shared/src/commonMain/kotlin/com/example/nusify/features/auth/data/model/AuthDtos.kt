package com.example.nusify.features.auth.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GoogleAuthRequestDto(
    val idToken: String
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String
)

@Serializable
data class AuthTokensDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long? = null
)

@Serializable
data class UserProfileDto(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String? = null
)
