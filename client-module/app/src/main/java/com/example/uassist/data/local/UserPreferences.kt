package com.example.uassist.data.local

import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_settings")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val LAST_NOTE_TIME = stringPreferencesKey("last_notification_seen_time")
    }

    val lastNotificationDate: Flow<LocalDateTime> = context.dataStore.data
        .map { prefs ->
            val dateStr = prefs[LAST_NOTE_TIME] ?: "1970-01-01T00:00:00"
            LocalDateTime.parse(dateStr)
        }

    suspend fun updateNotificationSeenTime(time: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_NOTE_TIME] = time
        }
    }
}