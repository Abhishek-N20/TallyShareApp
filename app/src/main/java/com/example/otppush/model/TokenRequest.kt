package com.example.otppush.model

data class TokenRequest(
    val mobile: String,
    val fcmToken: String
)