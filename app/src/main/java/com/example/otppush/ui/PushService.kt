package com.example.otppush.ui

import android.app.*
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.otppush.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class PushService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {

        val requestId = message.data["requestId"]
        val purpose = message.data["purpose"]
        val reference = message.data["reference"]
        val requiresOtp = message.data["requiresOtp"] == "true"

        val body = if (requiresOtp) {
            "$purpose OTP approval requested"
        } else {
            "$purpose approval requested"
        }

        showNotification(
            body,
            requestId,
            purpose,
            reference,
            requiresOtp
        )
    }

    private fun showNotification(
        text: String,
        requestId: String?,
        purpose: String?,
        reference: String?,
        requiresOtp: Boolean
    ) {

        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("requestId", requestId)
            putExtra("purpose", purpose)
            putExtra("reference", reference)
            putExtra("requiresOtp", requiresOtp)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "tallyshare"

        val manager = getSystemService(NotificationManager::class.java)

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                channelId,
                "TallyShare Requests",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("TallyShare")
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
