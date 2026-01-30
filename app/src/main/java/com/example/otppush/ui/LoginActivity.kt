package com.example.otppush.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.otppush.R
import com.example.otppush.api.ApiClient
import com.example.otppush.model.LoginRequest
import com.example.otppush.model.TokenRequest
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etMobile: EditText
    private lateinit var etOtp: EditText
    private lateinit var btnLogin: Button

    private var otpStep = false   // controls UI flow

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }

        etMobile = findViewById(R.id.etMobile)
        etOtp = findViewById(R.id.etOtp)
        btnLogin = findViewById(R.id.btnLogin)

        // initial state
        etOtp.visibility = View.GONE
        btnLogin.text = "CONTINUE"

        btnLogin.setOnClickListener {

            val mobile = etMobile.text.toString().trim()

            // ================================
            // STEP 1 → MOBILE VALIDATION
            // ================================
            if (!otpStep) {

                if (mobile.length != 10) {
                    Toast.makeText(
                        this,
                        "Enter valid mobile number",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                // move to OTP screen
                otpStep = true
                etOtp.visibility = View.VISIBLE
                btnLogin.text = "VERIFY OTP"
                etOtp.requestFocus()

                return@setOnClickListener
            }

            // ================================
            // STEP 2 → OTP VALIDATION
            // ================================
            val otp = etOtp.text.toString().trim()

            if (otp.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                try {

                    val response = ApiClient.api.login(
                        LoginRequest(
                            mobile = mobile,
                            otp = otp
                        )
                    )

                    if (response.success) {

                        // register FCM token
                        FirebaseMessaging.getInstance().token
                            .addOnSuccessListener { token ->
                                lifecycleScope.launch {
                                    ApiClient.api.registerToken(
                                        TokenRequest(
                                            mobile = mobile,
                                            fcmToken = token
                                        )
                                    )
                                }
                            }

                        getSharedPreferences("auth", MODE_PRIVATE)
                            .edit()
                            .putString("mobile", mobile)
                            .apply()

                        startActivity(
                            Intent(this@LoginActivity, HomeActivity::class.java)
                        )
                        finish()

                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            response.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Server not reachable",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
