package com.example.nusify.features.auth.domain.model

data class UserProfile(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String? = null
)
