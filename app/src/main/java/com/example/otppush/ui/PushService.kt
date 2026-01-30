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

        // ---------- Send broadcast to open app ----------
        val broadcastIntent = Intent("OTP_REQUEST").apply {
            putExtra("requestId", message.data["requestId"])
            putExtra("purpose", message.data["purpose"])
            putExtra("reference", message.data["reference"])
            putExtra("requiresOtp", message.data["requiresOtp"] == "true")
        }

        sendBroadcast(broadcastIntent)

        // ---------- Show notification ----------
        showNotification(message.data)
    }

    private fun showNotification(data: Map<String, String>) {

        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtras(Bundle().apply {
                putString("requestId", data["requestId"])
                putString("purpose", data["purpose"])
                putString("reference", data["reference"])
                putBoolean("requiresOtp", data["requiresOtp"] == "true")
            })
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
