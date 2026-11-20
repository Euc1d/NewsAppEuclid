package com.example.newsappeuclid.domain.repository

import com.example.newsappeuclid.domain.entity.Article
import com.example.newsappeuclid.domain.entity.Language
import com.example.newsappeuclid.domain.entity.RefreshConfig
import kotlinx.coroutines.flow.Flow

interface NewsRepository {

    fun startRefreshData(refreshConfig: RefreshConfig)
    fun getAllSubscriptions():Flow<List<String>>
    suspend fun addSubscription(topic: String)

    suspend fun updateArticlesForTopic(topic: String, language: Language): Boolean

    suspend fun removeSubscription(topic: String)

    suspend fun updateAllArticlesForAllSubscriptions(language: Language): List<String>

    fun getAllArticlesByTopics(topics: List<String>): Flow<List<Article>>

    suspend fun clearAllArticlesByTopics(topics: List<String>)

}