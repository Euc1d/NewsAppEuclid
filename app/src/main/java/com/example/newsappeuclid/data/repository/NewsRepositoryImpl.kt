package com.example.newsappeuclid.data.repository

import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.newsappeuclid.data.background.RefreshDataWorker
import com.example.newsappeuclid.data.local.ArticleDbModel
import com.example.newsappeuclid.data.local.NewsDao
import com.example.newsappeuclid.data.local.SubscriptionDbModel
import com.example.newsappeuclid.data.mapper.toDbModels
import com.example.newsappeuclid.data.mapper.toEntities
import com.example.newsappeuclid.data.mapper.toQueryParam
import com.example.newsappeuclid.data.remote.api.NewsApiService
import com.example.newsappeuclid.domain.entity.Article
import com.example.newsappeuclid.domain.entity.Language
import com.example.newsappeuclid.domain.entity.RefreshConfig
import com.example.newsappeuclid.domain.repository.NewsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

//3
class NewsRepositoryImpl @Inject constructor(
    private val newsDao: NewsDao,
    private val newsApiService: NewsApiService,
    private val workManager: WorkManager,
) : NewsRepository {


    override fun getAllSubscriptions(): Flow<List<String>> {
        return newsDao.getAllSubscriptions().map { subscriptions ->
            subscriptions.map { it.topic }
        }
    }

    override suspend fun addSubscription(topic: String) {
        newsDao.addSubscription(SubscriptionDbModel(topic))
    }

    override suspend fun updateArticlesForTopic(topic: String, language: Language): Boolean {
        val articles = loadArticles(topic, language)
        val ids = newsDao.addArticles(articles)
        return ids.any{ it != -1L}
    }


    override suspend fun removeSubscription(topic: String) {
        newsDao.removeSubscription(SubscriptionDbModel(topic))
    }

    override suspend fun updateAllArticlesForAllSubscriptions(language: Language):List<String> {
        val updatedTopics = mutableListOf<String>()
        val topics = newsDao.getAllSubscriptions().first()
        coroutineScope {
            launch {
                topics.forEach {
                    val id = updateArticlesForTopic(it.topic, language)
                    if (id){
                        updatedTopics.add(it.topic)
                    }
                }
            }
        }
        return updatedTopics
    }

    override fun getAllArticlesByTopics(topics: List<String>): Flow<List<Article>> {
        return newsDao.getAllArticlesByTopics(topics).map {
            it.toEntities()
        }
    }

    override suspend fun clearAllArticlesByTopics(topics: List<String>) {
        newsDao.clearAllArticlesByTopics(topics)
    }

    private suspend fun loadArticles(topic: String, language: Language): List<ArticleDbModel> {
        return try {
            newsApiService.loadArticles(topic, language.toQueryParam()).toDbModels(topic)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            Log.e("NewsRepository", e.stackTraceToString())
            listOf()
        }
    }

    //4
    override fun startRefreshData(refreshConfig: RefreshConfig) {

        val constraints = Constraints.Builder().setRequiredNetworkType(
            if (refreshConfig.wifiOnly){
                NetworkType.UNMETERED
            }else{
                NetworkType.CONNECTED
            }
        ).setRequiresBatteryNotLow(true)
            .build()


        val request = PeriodicWorkRequestBuilder<RefreshDataWorker>(
            repeatInterval = refreshConfig.interval.min.toLong(),
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        ).setConstraints(constraints)
            .build()


        workManager.enqueueUniquePeriodicWork(
            uniqueWorkName = "Refresh Article Data",
            existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request = request
        )
    }

}
