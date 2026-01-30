package com.example.otppush.ui

import android.content.*
import android.os.*
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.otppush.R
import com.example.otppush.api.ApiClient
import com.example.otppush.model.OtpSubmitRequest
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class HomeActivity : AppCompatActivity() {

    private lateinit var txtStatus: TextView
    private lateinit var txtPurpose: TextView
    private lateinit var txtReference: TextView
    private lateinit var txtRequestId: TextView
    private lateinit var txtExpiry: TextView
    private lateinit var etOtp: EditText
    private lateinit var btnApprove: Button
    private lateinit var btnDeny: Button
    private lateinit var actionButtons: LinearLayout
    private lateinit var cardRequest: View

    private var requestId: String? = null
    private var requiresOtp = false
    private var mobile = ""
    private var timer: CountDownTimer? = null

    // =====================================================
    // LIFECYCLE
    // =====================================================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        txtStatus = findViewById(R.id.txtStatus)
        txtPurpose = findViewById(R.id.txtPurpose)
        txtReference = findViewById(R.id.txtReference)
        txtRequestId = findViewById(R.id.txtRequestId)
        txtExpiry = findViewById(R.id.txtExpiry)
        etOtp = findViewById(R.id.etOtp)
        btnApprove = findViewById(R.id.btnApprove)
        btnDeny = findViewById(R.id.btnDeny)
        actionButtons = findViewById(R.id.actionButtons)
        cardRequest = findViewById(R.id.cardRequest)

        mobile = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("mobile", "") ?: ""

        showNoRequestUI()

        // Handle cold start
        handleIntent(intent)

        btnApprove.setOnClickListener { approve() }
        btnDeny.setOnClickListener { deny() }

        registerReceiver(
            pushReceiver,
            IntentFilter("OTP_REQUEST")
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(pushReceiver)
        timer?.cancel()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    // =====================================================
    // RECEIVE PUSH WHILE APP IS OPEN
    // =====================================================
    private val pushReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            handleIntent(intent)
        }
    }

    // =====================================================
    // HANDLE REQUEST
    // =====================================================
    private fun handleIntent(intent: Intent?) {

        val id = intent?.getStringExtra("requestId") ?: return

        timer?.cancel()

        requestId = id
        requiresOtp = intent.getBooleanExtra("requiresOtp", false)

        val expiresAt = intent.getLongExtra("expiresAt", 0L)
        val remainingMs = expiresAt - System.currentTimeMillis()

        if (remainingMs <= 0) {
            animateResult("EXPIRED", R.drawable.bg_status_expired)
            return
        }

        txtPurpose.text = intent.getStringExtra("purpose") ?: "Approval"
        txtReference.text = intent.getStringExtra("reference") ?: ""
        txtRequestId.text = id

        txtStatus.text = "PENDING"
        txtStatus.setBackgroundResource(R.drawable.bg_status_pending)

        cardRequest.visibility = View.VISIBLE
        actionButtons.visibility = View.VISIBLE
        etOtp.visibility = if (requiresOtp) View.VISIBLE else View.GONE

        startExpiryTimer(remainingMs)
    }

    // =====================================================
    // COUNTDOWN
    // =====================================================
    private fun startExpiryTimer(ms: Long) {

        timer = object : CountDownTimer(ms, 1000) {

            override fun onTick(left: Long) {
                val min = TimeUnit.MILLISECONDS.toMinutes(left)
                val sec = TimeUnit.MILLISECONDS.toSeconds(left) % 60
                txtExpiry.text = "Expires in %02d:%02d".format(min, sec)
            }

            override fun onFinish() {
                animateResult("EXPIRED", R.drawable.bg_status_expired)
            }

        }.start()
    }

    // =====================================================
    // APPROVE
    // =====================================================
    private fun approve() {

        if (requiresOtp && etOtp.text.isEmpty()) {
            Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
            return
        }

        timer?.cancel()

        lifecycleScope.launch {
            ApiClient.api.submitOtp(
                OtpSubmitRequest(
                    mobile = mobile,
                    requestId = requestId!!,
                    otp = if (requiresOtp) etOtp.text.toString() else "",
                    action = "APPROVE"
                )
            )

            animateResult("APPROVED", R.drawable.bg_status_approved)
        }
    }

    // =====================================================
    // DENY
    // =====================================================
    private fun deny() {

        timer?.cancel()

        lifecycleScope.launch {
            ApiClient.api.submitOtp(
                OtpSubmitRequest(
                    mobile = mobile,
                    requestId = requestId!!,
                    otp = "",
                    action = "DENY"
                )
            )

            animateResult("DENIED", R.drawable.bg_status_denied)
        }
    }

    // =====================================================
    // FINAL ANIMATION
    // =====================================================
    private fun animateResult(text: String, bg: Int) {

        txtStatus.text = text
        txtStatus.setBackgroundResource(bg)

        val fade = AlphaAnimation(1f, 0f)
        fade.duration = 800
        fade.startOffset = 700
        fade.fillAfter = true

        cardRequest.startAnimation(fade)

        cardRequest.postDelayed({
            showNoRequestUI()
            cardRequest.clearAnimation()
        }, 1500)
    }

    // =====================================================
    // EMPTY STATE
    // =====================================================
    private fun showNoRequestUI() {

        timer?.cancel()
        timer = null

        requestId = null
        etOtp.setText("")
        txtExpiry.text = ""

        cardRequest.visibility = View.GONE
        actionButtons.visibility = View.GONE
    }
}
