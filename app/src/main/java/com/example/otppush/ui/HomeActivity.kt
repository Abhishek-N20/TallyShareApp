package com.example.otppush.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.otppush.R
import com.example.otppush.api.ApiClient
import com.example.otppush.model.OtpSubmitRequest
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var txtPurpose: TextView
    private lateinit var txtReference: TextView
    private lateinit var otpLayout: LinearLayout
    private lateinit var etOtp: EditText
    private lateinit var btnApprove: Button
    private lateinit var btnDeny: Button

    private var requestId: String? = null
    private var requiresOtp = false
    private lateinit var mobile: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        txtPurpose = findViewById(R.id.txtPurpose)
        txtReference = findViewById(R.id.txtReference)
        otpLayout = findViewById(R.id.otpLayout)
        etOtp = findViewById(R.id.etOtp)
        btnApprove = findViewById(R.id.btnApprove)
        btnDeny = findViewById(R.id.btnDeny)

        mobile = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("mobile", "") ?: ""

        showNoRequest()

        handleIntent(intent)

        btnApprove.setOnClickListener { submit("APPROVE") }
        btnDeny.setOnClickListener { submit("DENY") }
    }

    // ✅ THIS NOW OVERRIDES CORRECTLY
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {

        val id = intent.getStringExtra("requestId") ?: return

        requestId = id
        requiresOtp = intent.getBooleanExtra("requiresOtp", false)

        txtPurpose.text = intent.getStringExtra("purpose") ?: "Approval"
        txtReference.text = intent.getStringExtra("reference") ?: ""

        otpLayout.visibility = if (requiresOtp) View.VISIBLE else View.GONE

        btnApprove.isEnabled = true
        btnDeny.isEnabled = true
    }

    private fun submit(action: String) {

        if (requiresOtp && etOtp.text.isEmpty()) {
            Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                ApiClient.api.submitOtp(
                    OtpSubmitRequest(
                        mobile = mobile,
                        requestId = requestId!!,
                        otp = if (requiresOtp) etOtp.text.toString() else "",
                        action = action
                    )
                )

                Toast.makeText(this@HomeActivity, "$action successful", Toast.LENGTH_SHORT).show()
                showNoRequest()

            } catch (_: Exception) {
                Toast.makeText(this@HomeActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showNoRequest() {
        requestId = null
        requiresOtp = false

        txtPurpose.text = "No pending requests"
        txtReference.text = ""
        etOtp.setText("")
        otpLayout.visibility = View.GONE

        btnApprove.isEnabled = false
        btnDeny.isEnabled = false
    }
}
