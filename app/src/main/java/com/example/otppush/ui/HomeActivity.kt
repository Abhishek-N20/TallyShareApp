package com.example.otppush.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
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

    // =====================================================
    // RECEIVER FOR FOREGROUND PUSH
    // =====================================================

    private val otpReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            handleIntent(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Views
        txtStatus = findViewById(R.id.txtStatus)
        txtPurpose = findViewById(R.id.txtPurpose)
        txtReference = findViewById(R.id.txtReference)
        etOtp = findViewById(R.id.etOtp)
        btnApprove = findViewById(R.id.btnApprove)
        btnDeny = findViewById(R.id.btnDeny)
        actionButtons = findViewById(R.id.actionButtons)

        mobile = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("mobile", "") ?: ""

        showNoRequestUI()

        // Handle launch from notification
        handleIntent(intent)

        btnApprove.setOnClickListener { approve() }
        btnDeny.setOnClickListener { deny() }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(otpReceiver, IntentFilter("OTP_REQUEST"))
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(otpReceiver)
    }

    // ✅ MUST NOT BE NULLABLE
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    // =====================================================
    // HANDLE REQUEST
    // =====================================================

    private fun handleIntent(intent: Intent?) {

        val id = intent?.getStringExtra("requestId") ?: return

        requestId = id
        requiresOtp = intent.getBooleanExtra("requiresOtp", false)

        txtPurpose.text =
            intent.getStringExtra("purpose") ?: "Approval Request"

        txtReference.text =
            intent.getStringExtra("reference") ?: ""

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

                showResultThenReset("APPROVED")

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

                showResultThenReset("DENIED")

            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // =====================================================
    // ANIMATION + RESET
    // =====================================================

    private fun showResultThenReset(result: String) {

        txtStatus.text = result
        txtStatus.setBackgroundColor(
            if (result == "APPROVED")
                Color.parseColor("#2E7D32")
            else
                Color.parseColor("#C62828")
        )

        actionButtons.animate()
            .alpha(0f)
            .setDuration(300)
            .withEndAction {
                actionButtons.visibility = View.GONE
                actionButtons.alpha = 1f

                actionButtons.postDelayed({
                    showNoRequestUI()
                }, 900)
            }
            .start()
    }

    // =====================================================
    // EMPTY STATE
    // =====================================================

    private fun showNoRequestUI() {
        requestId = null
        etOtp.setText("")
        txtStatus.text = "No pending requests"
        txtStatus.setBackgroundColor(Color.GRAY)
        txtPurpose.text = "—"
        txtReference.text = ""
        etOtp.visibility = View.GONE
        actionButtons.visibility = View.GONE
    }
}
