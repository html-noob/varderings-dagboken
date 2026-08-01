package com.example.vardedagboken.notifications

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AlarmScheduler {
    const val TYPE_MORNING = "morning"
    const val TYPE_EVENING = "evening"

    private const val REQUEST_CODE_MORNING = 2001
    private const val REQUEST_CODE_EVENING = 2002

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            return am.canScheduleExactAlarms()
        }
        return true
    }

    @SuppressLint("MissingPermission")
    fun scheduleDaily(context: Context, hour: Int, minute: Int, type: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = if (type == TYPE_MORNING) REQUEST_CODE_MORNING else REQUEST_CODE_EVENING

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.vardedagboken.ALARM_$type"
            putExtra("type", type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        if (canScheduleExact(context)) {
            am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
            )
        } else {
            // Fallback om användaren inte gett exakt-alarm-behörighet (Android 12+).
            // Notisen kan då komma några minuter försent.
            am.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
            )
        }
    }

    fun cancel(context: Context, type: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = if (type == TYPE_MORNING) REQUEST_CODE_MORNING else REQUEST_CODE_EVENING
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pendingIntent)
    }
}
