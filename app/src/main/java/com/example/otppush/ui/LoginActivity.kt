package com.example.otppush.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.otppush.R
import com.example.otppush.api.ApiClient
import com.example.otppush.model.LoginRequest
import kotlinx.coroutines.launch

import com.google.firebase.messaging.FirebaseMessaging
import com.example.otppush.model.TokenRequest

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        FirebaseMessaging.getInstance().token
            .addOnSuccessListener {
                println("FCM TOKEN = $it")
            }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }

        val etMobile = findViewById<EditText>(R.id.etMobile)
        val etOtp = findViewById<EditText>(R.id.etOtp)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {

            lifecycleScope.launch {

                try {
                    val response = ApiClient.api.login(
                        LoginRequest(
                            mobile = etMobile.text.toString(),
                            otp = etOtp.text.toString()
                        )
                    )

                    Toast.makeText(
                        this@LoginActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()

                    if (response.success) {

                        FirebaseMessaging.getInstance().token
                            .addOnSuccessListener { token ->

                                lifecycleScope.launch {
                                    ApiClient.api.registerToken(
                                        TokenRequest(
                                            mobile = etMobile.text.toString(),
                                            fcmToken = token
                                        )
                                    )
                                }
                            }

                        getSharedPreferences("auth", MODE_PRIVATE)
                            .edit()
                            .putString("mobile", etMobile.text.toString())
                            .apply()

                        startActivity(
                            Intent(this@LoginActivity, HomeActivity::class.java)
                        )
                        finish()
                    }

                } catch (e: Exception) {

                    Toast.makeText(
                        this@LoginActivity,
                        "Server not reachable",
                        Toast.LENGTH_LONG
                    ).show()

                    e.printStackTrace()
                }
            }
        }
    }
}
