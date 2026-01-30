package com.example.otppush.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.AlphaAnimation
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
    private lateinit var txtRequestId: TextView
    private lateinit var etOtp: EditText
    private lateinit var btnApprove: Button
    private lateinit var btnDeny: Button
    private lateinit var actionButtons: LinearLayout
    private lateinit var cardRequest: View

    private var requestId: String? = null
    private var requiresOtp = false
    private var mobile = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        txtStatus = findViewById(R.id.txtStatus)
        txtPurpose = findViewById(R.id.txtPurpose)
        txtReference = findViewById(R.id.txtReference)
        txtRequestId = findViewById(R.id.txtRequestId)
        etOtp = findViewById(R.id.etOtp)
        btnApprove = findViewById(R.id.btnApprove)
        btnDeny = findViewById(R.id.btnDeny)
        actionButtons = findViewById(R.id.actionButtons)
        cardRequest = findViewById(R.id.cardRequest)

        mobile = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("mobile", "") ?: ""

        showNoRequestUI()
        handleIntent(intent)

        btnApprove.setOnClickListener { approve() }
        btnDeny.setOnClickListener { deny() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    // =============================
    // HANDLE PUSH DATA
    // =============================
    private fun handleIntent(intent: Intent?) {

        val id = intent?.getStringExtra("requestId") ?: return

        requestId = id
        requiresOtp = intent.getBooleanExtra("requiresOtp", false)

        txtPurpose.text = intent.getStringExtra("purpose") ?: "Approval"
        txtReference.text = intent.getStringExtra("reference") ?: ""
        txtRequestId.text = id

        txtStatus.text = "PENDING"
        txtStatus.setBackgroundResource(R.drawable.bg_status_pending)

        cardRequest.visibility = View.VISIBLE
        actionButtons.visibility = View.VISIBLE
        etOtp.visibility = if (requiresOtp) View.VISIBLE else View.GONE
    }

    // =============================
    // APPROVE
    // =============================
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

                animateResult("APPROVED", R.drawable.bg_status_approved)

            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // =============================
    // DENY
    // =============================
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

                animateResult("DENIED", R.drawable.bg_status_denied)

            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Server error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // =============================
    // ANIMATION + RESET
    // =============================
    private fun animateResult(text: String, bg: Int) {

        txtStatus.text = text
        txtStatus.setBackgroundResource(bg)

        val fade = AlphaAnimation(1f, 0f)
        fade.duration = 900
        fade.startOffset = 700
        fade.fillAfter = true

        cardRequest.startAnimation(fade)

        cardRequest.postDelayed({
            showNoRequestUI()
            cardRequest.clearAnimation()
        }, 1600)
    }

    // =============================
    // EMPTY STATE
    // =============================
    private fun showNoRequestUI() {

        requestId = null
        etOtp.setText("")

        cardRequest.visibility = View.GONE
        actionButtons.visibility = View.GONE
    }
}
