package com.example.vardedagboken.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

private object Keys {
    val MORNING_HOUR = intPreferencesKey("morning_hour")
    val MORNING_MINUTE = intPreferencesKey("morning_minute")
    val EVENING_HOUR = intPreferencesKey("evening_hour")
    val EVENING_MINUTE = intPreferencesKey("evening_minute")
    val TODAYS_VALUE_ID = longPreferencesKey("todays_value_id")
    val TODAYS_DATE = stringPreferencesKey("todays_date")
}

class SettingsRepository(private val context: Context) {

    val morningTime: Flow<Pair<Int, Int>> = context.dataStore.data.map {
        Pair(it[Keys.MORNING_HOUR] ?: 8, it[Keys.MORNING_MINUTE] ?: 0)
    }

    val eveningTime: Flow<Pair<Int, Int>> = context.dataStore.data.map {
        Pair(it[Keys.EVENING_HOUR] ?: 20, it[Keys.EVENING_MINUTE] ?: 0)
    }

    val todaysValueId: Flow<Long?> = context.dataStore.data.map {
        it[Keys.TODAYS_VALUE_ID]
    }

    val todaysDate: Flow<String?> = context.dataStore.data.map {
        it[Keys.TODAYS_DATE]
    }

    suspend fun setMorningTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.MORNING_HOUR] = hour
            it[Keys.MORNING_MINUTE] = minute
        }
    }

    suspend fun setEveningTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.EVENING_HOUR] = hour
            it[Keys.EVENING_MINUTE] = minute
        }
    }

    suspend fun setTodaysValue(valueId: Long, date: String) {
        context.dataStore.edit {
            it[Keys.TODAYS_VALUE_ID] = valueId
            it[Keys.TODAYS_DATE] = date
        }
    }

    suspend fun getMorningTimeOnce(): Pair<Int, Int> = morningTime.first()
    suspend fun getEveningTimeOnce(): Pair<Int, Int> = eveningTime.first()
    suspend fun getTodaysValueIdOnce(): Long? = todaysValueId.first()
    suspend fun getTodaysDateOnce(): String? = todaysDate.first()
}
