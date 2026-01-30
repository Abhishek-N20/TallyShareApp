package com.example.otppush.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.otppush.R
import com.example.otppush.api.ApiClient
import com.example.otppush.model.OtpSubmitRequest
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var txtPurpose: TextView
    private lateinit var txtReference: TextView
    private lateinit var etOtp: EditText
    private lateinit var btnApprove: Button
    private lateinit var btnDeny: Button

    private var requestId: String? = null
    private var requiresOtp = false
    private lateinit var mobile: String

    // 🔔 Refresh screen even when app already open
    private val otpReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            loadRequest(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        txtPurpose = findViewById(R.id.txtPurpose)
        txtReference = findViewById(R.id.txtReference)
        etOtp = findViewById(R.id.etOtp)
        btnApprove = findViewById(R.id.btnApprove)
        btnDeny = findViewById(R.id.btnDeny)

        mobile = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("mobile", "") ?: ""

        // Load if opened via notification
        loadRequest(intent)

        btnApprove.setOnClickListener { submit("APPROVE") }
        btnDeny.setOnClickListener { submit("DENY") }

        // listen when notification arrives without clicking
        registerReceiver(
            otpReceiver,
            IntentFilter("OTP_NEW_REQUEST"),
            RECEIVER_NOT_EXPORTED
        )
    }

    private fun loadRequest(intent: Intent?) {

        val id = intent?.getStringExtra("requestId")

        if (id == null) {
            showEmpty()
            return
        }

        requestId = id
        requiresOtp = intent.getBooleanExtra("requiresOtp", false)

        txtPurpose.text =
            intent.getStringExtra("purpose") ?: "Approval Request"

        txtReference.text =
            intent.getStringExtra("reference") ?: ""

        etOtp.visibility = if (requiresOtp) View.VISIBLE else View.GONE

        btnApprove.isEnabled = true
        btnDeny.isEnabled = true
    }

    private fun showEmpty() {
        requestId = null
        txtPurpose.text = "No pending requests"
        txtReference.text = ""
        etOtp.setText("")
        etOtp.visibility = View.GONE

        btnApprove.isEnabled = false
        btnDeny.isEnabled = false
    }

    private fun submit(action: String) {

        if (requestId == null) return

        val otp =
            if (requiresOtp) etOtp.text.toString().trim()
            else ""

        if (requiresOtp && otp.isEmpty()) {
            Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                ApiClient.api.submitOtp(
                    OtpSubmitRequest(
                        mobile = mobile,
                        requestId = requestId!!,
                        otp = otp,
                        action = action
                    )
                )

                Toast.makeText(
                    this@HomeActivity,
                    "Request $action successful",
                    Toast.LENGTH_SHORT
                ).show()

                showEmpty()

            } catch (e: Exception) {
                Toast.makeText(
                    this@HomeActivity,
                    "Server not reachable",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(otpReceiver)
    }
}
