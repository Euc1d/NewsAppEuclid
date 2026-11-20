package com.example.newsappeuclid.data.background

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.newsappeuclid.domain.usecases.settings.GetSettingsUseCase
import com.example.newsappeuclid.domain.usecases.subsctiption.UpdateAllArticlesForAllSubscriptionsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

//1
@HiltWorker
class RefreshDataWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val updateAllArticlesForAllSubscriptionsUseCase: UpdateAllArticlesForAllSubscriptionsUseCase,
    private val notificationsHelper: NotificationsHelper,
    private val getSettingsUseCase: GetSettingsUseCase
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        Log.d("RefreshDataWorker","Start success")

        val topics = updateAllArticlesForAllSubscriptionsUseCase()
        val settings = getSettingsUseCase().first()

        if (topics.isNotEmpty() && settings.notificationEnabled){
            notificationsHelper.showNewArticlesNotification(topics)
        }
        Log.d("RefreshDataWorker","Finish")
        return Result.success()
    }
}