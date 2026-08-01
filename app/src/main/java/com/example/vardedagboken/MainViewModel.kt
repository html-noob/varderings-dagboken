package com.example.vardedagboken

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vardedagboken.data.AppDatabase
import com.example.vardedagboken.data.JournalEntry
import com.example.vardedagboken.data.SettingsRepository
import com.example.vardedagboken.data.ValueItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)
    val settings = SettingsRepository(app)

    val values = db.valueDao().getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries = db.journalDao().getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addValue(name: String, description: String) {
        viewModelScope.launch {
            db.valueDao().insert(ValueItem(name = name, description = description))
        }
    }

    fun updateValue(value: ValueItem) {
        viewModelScope.launch { db.valueDao().update(value) }
    }

    fun deleteValue(value: ValueItem) {
        viewModelScope.launch { db.valueDao().delete(value) }
    }

    fun addJournalEntry(valueId: Long, valueName: String, text: String) {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            db.journalDao().insert(
                JournalEntry(valueId = valueId, valueNameSnapshot = valueName, date = today, text = text)
            )
        }
    }

    fun deleteJournalEntry(entry: JournalEntry) {
        viewModelScope.launch { db.journalDao().delete(entry) }
    }

    fun updateJournalEntry(entry: JournalEntry) {
        viewModelScope.launch { db.journalDao().update(entry) }
    }

    fun setMorningTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settings.setMorningTime(hour, minute)
            com.example.vardedagboken.notifications.AlarmScheduler.scheduleDaily(
                getApplication(), hour, minute, com.example.vardedagboken.notifications.AlarmScheduler.TYPE_MORNING
            )
        }
    }

    fun setEveningTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settings.setEveningTime(hour, minute)
            com.example.vardedagboken.notifications.AlarmScheduler.scheduleDaily(
                getApplication(), hour, minute, com.example.vardedagboken.notifications.AlarmScheduler.TYPE_EVENING
            )
        }
    }

    fun chooseValueForToday(value: ValueItem) {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            settings.setTodaysValue(value.id, today)
        }
    }
}
