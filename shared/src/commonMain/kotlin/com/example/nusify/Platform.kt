package com.example.nusify

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform