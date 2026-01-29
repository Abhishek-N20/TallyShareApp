package com.example.otppush.ui

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.otppush.R
import com.example.otppush.api.ApiClient
import com.example.otppush.model.OtpSubmitRequest
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var txtRequest: TextView
    private lateinit var txtPurpose: TextView
    private lateinit var txtReference: TextView
    private lateinit var etOtp: EditText
    private lateinit var btnApprove: Button
    private lateinit var btnDeny: Button

    private var requestId: String? = null
    private lateinit var mobile: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        txtRequest = findViewById(R.id.txtRequestId)
        txtPurpose = findViewById(R.id.txtPurpose)
        txtReference = findViewById(R.id.txtReference)
        etOtp = findViewById(R.id.etOtp)
        btnApprove = findViewById(R.id.btnApprove)
        btnDeny = findViewById(R.id.btnDeny)

        mobile = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("mobile", "") ?: ""

        handleIntent(intent)

        btnApprove.setOnClickListener { submit("APPROVE") }
        btnDeny.setOnClickListener { submit("DENY") }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {

        requestId = intent?.getStringExtra("requestId")
        val purpose = intent?.getStringExtra("purpose")
        val reference = intent?.getStringExtra("reference")

        if (requestId == null) {
            reset()
            return
        }

        txtRequest.text = requestId
        txtPurpose.text = purpose ?: "OTP Approval"
        txtReference.text = reference ?: ""

        etOtp.isEnabled = true
        btnApprove.isEnabled = true
        btnDeny.isEnabled = true
    }

    private fun submit(action: String) {

        val otp = etOtp.text.toString().trim()

        if (action == "APPROVE" && otp.isEmpty()) {
            Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            ApiClient.api.submitOtp(
                OtpSubmitRequest(
                    mobile,
                    requestId!!,
                    if (action == "APPROVE") otp else "",
                    action
                )
            )

            Toast.makeText(this@HomeActivity, "Submitted", Toast.LENGTH_SHORT).show()
            reset()
        }
    }

    private fun reset() {
        txtRequest.text = "No active request"
        txtPurpose.text = "Waiting for OTP"
        txtReference.text = ""
        etOtp.setText("")
        etOtp.isEnabled = false
        btnApprove.isEnabled = false
        btnDeny.isEnabled = false
    }
}
