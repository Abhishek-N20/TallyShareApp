package com.example.otppush.ui

import android.app.*
import android.content.Intent
import android.os.Bundle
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
        val expiresAt = message.data["expiresAt"]?.toLongOrNull() ?: 0L

        // 🔥 Broadcast (app already open)
        val broadcastIntent = Intent("OTP_REQUEST").apply {
            putExtra("requestId", requestId)
            putExtra("purpose", purpose)
            putExtra("reference", reference)
            putExtra("requiresOtp", requiresOtp)
            putExtra("expiresAt", expiresAt)
        }
        sendBroadcast(broadcastIntent)

        // 🔔 Notification
        showNotification(requestId, purpose, reference, requiresOtp, expiresAt)
    }

    private fun showNotification(
        requestId: String?,
        purpose: String?,
        reference: String?,
        requiresOtp: Boolean,
        expiresAt: Long
    ) {

        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("requestId", requestId)
            putExtra("purpose", purpose)
            putExtra("reference", reference)
            putExtra("requiresOtp", requiresOtp)
            putExtra("expiresAt", expiresAt)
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
            manager.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "TallyShare",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("TallyShare")
            .setContentText("New approval request")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}

