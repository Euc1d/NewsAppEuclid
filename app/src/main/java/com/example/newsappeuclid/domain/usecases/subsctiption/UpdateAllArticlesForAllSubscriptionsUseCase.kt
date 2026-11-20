package com.example.newsappeuclid.domain.usecases.subsctiption

import com.example.newsappeuclid.domain.repository.NewsRepository
import com.example.newsappeuclid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class UpdateAllArticlesForAllSubscriptionsUseCase
@Inject constructor(
    private val repository: NewsRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(): List<String> {
        val language = settingsRepository.getSettings().first().language
        val updated = repository.updateAllArticlesForAllSubscriptions(language)
        return updated
    }
}