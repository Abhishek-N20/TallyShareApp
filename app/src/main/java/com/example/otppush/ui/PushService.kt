package com.example.otppush.ui

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.otppush.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class PushService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {

        val requestId = message.data["requestId"] ?: return
        val purpose = message.data["purpose"] ?: "Approval Request"
        val reference = message.data["reference"] ?: ""
        val requiresOtp = message.data["requiresOtp"] == "true"

        // 🔁 Update UI instantly if app already open
        sendBroadcast(
            Intent("OTP_NEW_REQUEST").apply {
                putExtra("requestId", requestId)
                putExtra("purpose", purpose)
                putExtra("reference", reference)
                putExtra("requiresOtp", requiresOtp)
            }
        )

        // 🔔 Always show notification
        showNotification(purpose, reference, requestId, requiresOtp)
    }

    private fun showNotification(
        purpose: String,
        reference: String,
        requestId: String,
        requiresOtp: Boolean
    ) {

        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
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

        val channelId = "tallyshare_approval"

        val manager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "TallyShare Approvals",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val notificationText =
            if (requiresOtp)
                "OTP approval requested"
            else
                "Approval requested"

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("TallyShare")
            .setContentText(notificationText)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$purpose\n$reference"
                )
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(requestId.hashCode(), notification)
    }
}
