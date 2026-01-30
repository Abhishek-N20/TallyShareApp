package com.example.otppush.model

data class OtpSubmitRequest(
    val mobile: String,
    val requestId: String,
    val otp: String?,
    val action: String    // APPROVE / DENY
)
