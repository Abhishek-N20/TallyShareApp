package com.example.otppush.ui

import android.content.Intent
import android.graphics.Color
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

    private lateinit var txtStatus: TextView
    private lateinit var txtPurpose: TextView
    private lateinit var txtReference: TextView
    private lateinit var etOtp: EditText
    private lateinit var btnApprove: Button
    private lateinit var btnDeny: Button
    private lateinit var actionButtons: LinearLayout

    private var requestId: String? = null
    private var requiresOtp = false
    private lateinit var mobile: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // ---------------- Views ----------------
        txtStatus = findViewById(R.id.txtStatus)
        txtPurpose = findViewById(R.id.txtPurpose)
        txtReference = findViewById(R.id.txtReference)
        etOtp = findViewById(R.id.etOtp)
        btnApprove = findViewById(R.id.btnApprove)
        btnDeny = findViewById(R.id.btnDeny)
        actionButtons = findViewById(R.id.actionButtons)

        mobile = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("mobile", "") ?: ""

        // default UI
        showNoRequestUI()

        // handle notification data
        handleIntent(intent)

        btnApprove.setOnClickListener { approve() }
        btnDeny.setOnClickListener { deny() }
    }

    // 🔥 Called when app already open and notification arrives
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    // =====================================================
    // HANDLE REQUEST FROM PUSH
    // =====================================================

    private fun handleIntent(intent: Intent?) {

        val id = intent?.getStringExtra("requestId") ?: return

        requestId = id
        requiresOtp = intent.getBooleanExtra("requiresOtp", false)

        val purpose = intent.getStringExtra("purpose") ?: "Approval Request"
        val reference = intent.getStringExtra("reference") ?: ""

        txtPurpose.text = purpose
        txtReference.text = reference

        txtStatus.text = "PENDING"
        txtStatus.setBackgroundColor(Color.parseColor("#F9A825"))

        actionButtons.visibility = View.VISIBLE
        etOtp.visibility = if (requiresOtp) View.VISIBLE else View.GONE
    }

    // =====================================================
    // APPROVE
    // =====================================================

    private fun approve() {

        if (requiresOtp && etOtp.text.toString().isEmpty()) {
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
                        action = "APPROVE"
                    )
                )

                txtStatus.text = "APPROVED"
                txtStatus.setBackgroundColor(Color.parseColor("#2E7D32"))

                clearRequest()

            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // =====================================================
    // DENY
    // =====================================================

    private fun deny() {

        lifecycleScope.launch {
            try {
                ApiClient.api.submitOtp(
                    OtpSubmitRequest(
                        mobile = mobile,
                        requestId = requestId!!,
                        otp = "",
                        action = "DENY"
                    )
                )

                txtStatus.text = "DENIED"
                txtStatus.setBackgroundColor(Color.parseColor("#C62828"))

                clearRequest()

            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // =====================================================
    // RESET UI
    // =====================================================

    private fun clearRequest() {
        requestId = null
        etOtp.setText("")
        actionButtons.visibility = View.GONE
    }

    private fun showNoRequestUI() {
        txtStatus.text = "No pending requests"
        txtStatus.setBackgroundColor(Color.GRAY)
        txtPurpose.text = "—"
        txtReference.text = ""
        etOtp.visibility = View.GONE
        actionButtons.visibility = View.GONE
    }
}
