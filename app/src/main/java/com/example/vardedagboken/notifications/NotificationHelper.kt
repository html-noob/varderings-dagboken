package com.example.vardedagboken.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.vardedagboken.MainActivity
import com.example.vardedagboken.R

object NotificationHelper {
    const val CHANNEL_ID = "vardedagboken_channel"
    const val MORNING_NOTIFICATION_ID = 1001
    const val EVENING_NOTIFICATION_ID = 1002

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Värdedagboken",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Påminnelser om dagens värdering och kvällens reflektion"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun showMorningNotification(context: Context, valueName: String?) {
        val text = if (valueName != null) {
            "Dagens värdering är: $valueName"
        } else {
            "Du har inte aktiverat någon värdering ännu"
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("destination", "home")
        }
        val pendingIntent = PendingIntent.getActivity(
            context, MORNING_NOTIFICATION_ID, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Dagens värdering")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(MORNING_NOTIFICATION_ID, notification)
    }

    fun showEveningNotification(context: Context, valueName: String?) {
        val text = if (valueName != null) {
            "Skriv något om $valueName innan dagen är slut"
        } else {
            "Skriv en rad i din dagbok innan dagen är slut"
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("destination", "write")
        }
        val pendingIntent = PendingIntent.getActivity(
            context, EVENING_NOTIFICATION_ID, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Dags att skriva")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(EVENING_NOTIFICATION_ID, notification)
    }
}
