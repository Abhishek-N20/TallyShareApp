package com.example.otppush.api

import com.example.otppush.model.OtpSubmitRequest
import com.example.otppush.model.LoginRequest
import com.example.otppush.model.LoginResponse
import com.example.otppush.model.TokenRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("mobile/login")
    suspend fun login(
        @Body body: LoginRequest
    ): LoginResponse


    // ✅ ADD THIS BELOW
    @POST("mobile/register-token")
    suspend fun registerToken(
        @Body body: TokenRequest
    )

    @POST("mobile/otp/submit")
    suspend fun submitOtp(
        @Body body: OtpSubmitRequest
    )
}
