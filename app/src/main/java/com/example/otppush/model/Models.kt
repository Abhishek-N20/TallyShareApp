package com.example.otppush.model

data class LoginRequest(
    val mobile: String,
    val otp: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: DeviceData?
)

data class DeviceData(
    val deviceId: String,
    val secret: String
)
