package com.example.newsappeuclid.domain.repository

import com.example.newsappeuclid.domain.entity.Language
import com.example.newsappeuclid.domain.entity.Settings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun getSettings(): Flow<Settings>

    suspend fun updateLanguage(language: Language)

    suspend fun updateInterval(min: Int)

    suspend fun updateNotificationEnabled(enabled : Boolean)

    suspend fun updateWifiOnly(wifiOnly: Boolean)
}