package com.example.newsappeuclid.domain.usecases.settings

import com.example.newsappeuclid.domain.entity.Language
import com.example.newsappeuclid.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateLanguageUseCase @Inject constructor(
    private val repository: SettingsRepository
){
    suspend operator fun invoke(language: Language){
        repository.updateLanguage(language)
    }
}