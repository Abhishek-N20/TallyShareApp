package com.example.otppush.model

data class OtpRequest(
    val requestId: String,
    val type: String,     // OTP / APPROVAL
    val purpose: String,
    val reference: String,
    val expiryTime: Long
)
