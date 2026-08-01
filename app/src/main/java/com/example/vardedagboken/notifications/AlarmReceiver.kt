package com.example.vardedagboken.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf

/**
 * Tar emot larmet och lämnar snabbt över det tunga jobbet (databas/DataStore-anrop,
 * ny notis, omschemaläggning) till en Worker, eftersom BroadcastReceiver bara får
 * leva under några sekunder.
 */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra("type") ?: return
        val pendingResult = goAsync()

        val workRequest = OneTimeWorkRequestBuilder<AlarmWorker>()
            .setInputData(workDataOf("type" to type))
            .build()
        WorkManager.getInstance(context).enqueue(workRequest)

        pendingResult.finish()
    }
}
