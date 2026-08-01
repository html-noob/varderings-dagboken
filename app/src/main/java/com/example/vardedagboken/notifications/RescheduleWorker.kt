package com.example.vardedagboken.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.vardedagboken.data.SettingsRepository

class RescheduleWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val settings = SettingsRepository(applicationContext)
        val (mh, mm) = settings.getMorningTimeOnce()
        val (eh, em) = settings.getEveningTimeOnce()
        AlarmScheduler.scheduleDaily(applicationContext, mh, mm, AlarmScheduler.TYPE_MORNING)
        AlarmScheduler.scheduleDaily(applicationContext, eh, em, AlarmScheduler.TYPE_EVENING)
        return Result.success()
    }
}
