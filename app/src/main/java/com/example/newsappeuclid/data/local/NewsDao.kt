package com.example.newsappeuclid.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addSubscription(subscriptionDbModel: SubscriptionDbModel)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addArticles(articles: List<ArticleDbModel>): List<Long>

    @Query("SELECT * FROM subscription")
    fun getAllSubscriptions(): Flow<List<SubscriptionDbModel>>

    @Transaction
    @Delete
    suspend fun removeSubscription(subscriptionDbModel: SubscriptionDbModel)

    @Query("DELETE FROM articles WHERE topic IN (:topics)")
    suspend fun clearAllArticlesByTopics(topics: List<String>)

    @Query("SELECT * FROM articles WHERE topic IN (:topics) ORDER BY publishedAt DESC")
    fun getAllArticlesByTopics(topics: List<String>): Flow<List<ArticleDbModel>>

    @Query("DELETE FROM articles WHERE topic IN (:topics)")
    suspend fun removeArticlesByTopics(topics: List<String>)
}