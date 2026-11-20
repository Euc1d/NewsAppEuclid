package com.example.newsappeuclid.domain.usecases.settings

import com.example.newsappeuclid.domain.entity.Settings
import com.example.newsappeuclid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository
){
    operator fun invoke(): Flow<Settings>{
        return  repository.getSettings()
    }
}