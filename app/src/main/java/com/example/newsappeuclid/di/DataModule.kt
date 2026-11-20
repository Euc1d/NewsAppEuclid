package com.example.newsappeuclid.di

import android.content.Context
import androidx.room.Room.databaseBuilder
import androidx.work.WorkManager
import com.example.newsappeuclid.data.local.NewsDao
import com.example.newsappeuclid.data.local.NewsDataBase
import com.example.newsappeuclid.data.remote.api.NewsApiService
import com.example.newsappeuclid.data.repository.NewsRepositoryImpl
import com.example.newsappeuclid.data.repository.SettingsRepositoryImpl
import com.example.newsappeuclid.domain.repository.NewsRepository
import com.example.newsappeuclid.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {
    @Binds
    @Singleton
    fun bindNewsRepository(repositoryImpl: NewsRepositoryImpl ): NewsRepository

    @Binds
    @Singleton
    fun bindSettingsRepository(settingsRepositoryImpl: SettingsRepositoryImpl): SettingsRepository

    //2
    companion object{
        @Provides
        @Singleton
        fun provideWorkManager(
            @ApplicationContext context: Context
        ): WorkManager {
            return WorkManager.getInstance(context)
        }



        @Provides
        @Singleton
        fun provideJson(): Json{
            return Json{
                ignoreUnknownKeys = true
                coerceInputValues = true
            }
        }
        @Provides
        @Singleton
        fun provideConverter(json: Json): Converter.Factory{
            return json.asConverterFactory(
                "application/json".toMediaType()
            )
        }

        @Provides
        @Singleton
        fun provideRetrofit(
            converter: Converter.Factory
        ): Retrofit{
            return Retrofit.Builder()
                .baseUrl("https://newsapi.org/")
                .addConverterFactory(converter)
                .build()
        }

        @Provides
        @Singleton
        fun provideApiService(
            retrofit: Retrofit
        ): NewsApiService{
            return retrofit.create()
        }


        @Provides
        @Singleton
        fun provideDataBase(
            @ApplicationContext context: Context
        ): NewsDataBase{
            return databaseBuilder(
                context = context,
                klass = NewsDataBase::class.java,
                name = "news.db"
            ).fallbackToDestructiveMigration(true).build()
        }

        @Provides
        @Singleton
        fun provideNewsDao(
            dataBase: NewsDataBase
        ): NewsDao{
            return dataBase.NewsDao()
        }
    }
}