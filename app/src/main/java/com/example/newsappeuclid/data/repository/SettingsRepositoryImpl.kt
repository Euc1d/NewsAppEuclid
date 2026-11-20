package com.example.newsappeuclid.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.newsappeuclid.domain.mapper.toInterval
import com.example.newsappeuclid.domain.entity.Language
import com.example.newsappeuclid.domain.entity.Settings
import com.example.newsappeuclid.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : SettingsRepository {
    private val languageKey = stringPreferencesKey("language")
    private val intervalKey = intPreferencesKey("interval")
    private val notificationEnabledKey = booleanPreferencesKey("notification_enabled")
    private val wifiOnlyKey = booleanPreferencesKey("wifi_only")


    override fun getSettings(): Flow<Settings> {
        val settings = context.dataStore.data.map { preferences ->
            Settings(
                language = Language.valueOf(preferences[languageKey] ?: Settings.DEFAULT_LANGUAGE.name ),
                interval = preferences[intervalKey]?.toInterval() ?: Settings.DEFAULT_INTERVAL,
                wifiOnly = preferences[wifiOnlyKey] ?: Settings.DEFAULT_WIFI_ONLY,
                notificationEnabled = preferences[notificationEnabledKey] ?:  Settings.DEFAULT_NOTIFICATION_ENABLED
            )
        }
        return settings
    }

    override suspend fun updateLanguage(language: Language) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[languageKey] = language.name
            }
        }
    }

    override suspend fun updateInterval(min: Int) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[intervalKey] = min
            }
        }
    }

    override suspend fun updateNotificationEnabled(enabled: Boolean) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[notificationEnabledKey] = enabled
            }
        }
    }

    override suspend fun updateWifiOnly(wifiOnly: Boolean) {
        context.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[wifiOnlyKey] = wifiOnly
            }
        }    }
}