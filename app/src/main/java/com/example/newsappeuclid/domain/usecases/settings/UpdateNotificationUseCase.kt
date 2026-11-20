package com.example.newsappeuclid.domain.usecases.settings

import com.example.newsappeuclid.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateNotificationUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(enabled: Boolean){
        repository.updateNotificationEnabled(enabled)
    }
}