package com.example.newsappeuclid.domain.usecases.subsctiption

import com.example.newsappeuclid.domain.repository.NewsRepository
import javax.inject.Inject

class ClearAllArticlesByTopicsUseCase
@Inject constructor(private val repository: NewsRepository) {
    suspend operator fun invoke(topics: List<String>) {
        repository.clearAllArticlesByTopics(topics)
    }
}