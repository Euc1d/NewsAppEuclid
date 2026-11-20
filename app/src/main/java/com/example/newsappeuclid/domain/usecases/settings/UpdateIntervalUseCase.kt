package com.example.newsappeuclid.domain.usecases.settings

import com.example.newsappeuclid.domain.entity.Interval
import com.example.newsappeuclid.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateIntervalUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(interval: Interval){
        repository.updateInterval(interval.min)
    }
}