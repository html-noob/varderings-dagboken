package com.example.vardedagboken.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.vardedagboken.data.AppDatabase
import com.example.vardedagboken.data.SettingsRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val type = inputData.getString("type") ?: return Result.failure()
        val db = AppDatabase.getInstance(applicationContext)
        val settings = SettingsRepository(applicationContext)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        when (type) {
            AlarmScheduler.TYPE_MORNING -> {
                val active = db.valueDao().getActiveValues()
                if (active.isNotEmpty()) {
                    val chosen = active.random()
                    settings.setTodaysValue(chosen.id, todayStr)
                    NotificationHelper.showMorningNotification(applicationContext, chosen.name)
                } else {
                    NotificationHelper.showMorningNotification(applicationContext, null)
                }
                val (h, m) = settings.getMorningTimeOnce()
                AlarmScheduler.scheduleDaily(applicationContext, h, m, AlarmScheduler.TYPE_MORNING)
            }

            AlarmScheduler.TYPE_EVENING -> {
                val savedDate = settings.getTodaysDateOnce()
                val valueId = settings.getTodaysValueIdOnce()
                val valueName = if (savedDate == todayStr && valueId != null) {
                    db.valueDao().getById(valueId)?.name
                } else null
                NotificationHelper.showEveningNotification(applicationContext, valueName)
                val (h, m) = settings.getEveningTimeOnce()
                AlarmScheduler.scheduleDaily(applicationContext, h, m, AlarmScheduler.TYPE_EVENING)
            }
        }
        return Result.success()
    }
}
