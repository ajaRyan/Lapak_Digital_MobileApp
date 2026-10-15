package com.example.nusify.features.auth.domain.model

data class UserSession(
    val user: UserProfile? = null,
    val isAuthenticated: Boolean = false
)
