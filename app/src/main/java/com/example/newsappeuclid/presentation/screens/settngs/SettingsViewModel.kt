package com.example.newsappeuclid.presentation.screens.settngs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsappeuclid.domain.entity.Language
import com.example.newsappeuclid.domain.entity.Settings
import com.example.newsappeuclid.domain.mapper.toInterval
import com.example.newsappeuclid.domain.usecases.settings.GetSettingsUseCase
import com.example.newsappeuclid.domain.usecases.settings.UpdateIntervalUseCase
import com.example.newsappeuclid.domain.usecases.settings.UpdateLanguageUseCase
import com.example.newsappeuclid.domain.usecases.settings.UpdateNotificationUseCase
import com.example.newsappeuclid.domain.usecases.settings.UpdateWifiOnlyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateIntervalUseCase: UpdateIntervalUseCase,
    private val updateLanguageUseCase: UpdateLanguageUseCase,
    private val updateNotificationUseCase: UpdateNotificationUseCase,
    private val updateWifiOnlyUseCase: UpdateWifiOnlyUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(
        Settings(
            language = Settings.DEFAULT_LANGUAGE,
            interval = Settings.DEFAULT_INTERVAL,
            notificationEnabled = Settings.DEFAULT_NOTIFICATION_ENABLED,
            wifiOnly = Settings.DEFAULT_WIFI_ONLY
        )
    )

    val state = _state.asStateFlow()

    init {
        observeSettings()
    }

    fun observeSettings() {
        getSettingsUseCase().onEach { settings ->
            _state.value = settings
        }.launchIn(viewModelScope)
    }

    fun processCommands(command: SettingCommands) {
        when (command) {
            is SettingCommands.SwitchNotification -> {
                viewModelScope.launch {
                    updateNotificationUseCase(command.enabled)
                }
            }

            is SettingCommands.SwitchWifiOnly -> {
                viewModelScope.launch {
                    updateWifiOnlyUseCase(command.wifiOnly)
                }
            }

            is SettingCommands.UpdateInterval -> {
                viewModelScope.launch {
                    updateIntervalUseCase(command.min.toInterval())
                }
            }

            is SettingCommands.UpdateLanguage -> {
                viewModelScope.launch {
                    updateLanguageUseCase(command.language)
                }
            }
        }
    }
}

sealed interface SettingCommands {
    data class UpdateInterval(val min: Int) : SettingCommands

    data class UpdateLanguage(val language: Language) : SettingCommands

    data class SwitchNotification(val enabled: Boolean) : SettingCommands

    data class SwitchWifiOnly(val wifiOnly: Boolean) : SettingCommands
}