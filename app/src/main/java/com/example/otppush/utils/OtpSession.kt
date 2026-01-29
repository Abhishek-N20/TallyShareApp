package com.example.otppush.utils

object OtpSession {
    var activeRequestId: String? = null
    var otp: String? = null
    var expiresAt: Long = 0
}
