package com.example.newsappeuclid.data.local

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(
    entities = [ArticleDbModel::class, SubscriptionDbModel::class],
    version = 1,
    exportSchema = false
)
abstract class NewsDataBase: RoomDatabase() {
    abstract fun NewsDao(): NewsDao
}