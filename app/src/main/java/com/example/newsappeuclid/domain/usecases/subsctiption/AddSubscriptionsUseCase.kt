package com.example.newsappeuclid.domain.usecases.subsctiption

import com.example.newsappeuclid.domain.repository.NewsRepository
import com.example.newsappeuclid.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

class AddSubscriptionsUseCase
@Inject constructor(
    private val repository: NewsRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(topic: String) {
        val language = settingsRepository.getSettings().first().language
        repository.addSubscription(topic)
        CoroutineScope(currentCoroutineContext()).launch {
            repository.updateArticlesForTopic(topic, language)
        }
    }
}