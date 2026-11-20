package com.example.newsappeuclid

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.newsappeuclid.presentation.startup.AppStartUpManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

//7
@HiltAndroidApp
class NewsApp: Application(), Configuration.Provider{

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var appStartUpManager: AppStartUpManager

    override val workManagerConfiguration: Configuration
        get() =  Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        appStartUpManager.startRefreshData()
    }
}