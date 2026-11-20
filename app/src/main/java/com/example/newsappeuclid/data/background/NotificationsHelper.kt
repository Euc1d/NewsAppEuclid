package com.example.newsappeuclid.data.background

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import com.example.newsappeuclid.R
import com.example.newsappeuclid.presentation.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class NotificationsHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val notificationManager = context.getSystemService<NotificationManager>()


    init {  // обрати внимание что  init блок над кидать всегда полсе своиств что бы не словить
        // null pointer exception и выше чем все методы в целях читаемости кода для других
        // разработчиков
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) { // channels есть только у апи 26 и выше.
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.new_articles),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun showNewArticlesNotification(topics: List<String>) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            PENDING_INTENT_REQUEST_CODE_NOTIFICATION_ARTICLE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            //мютейбл или имютейбл передавать обязательно
            // так как у api 31 и выше
            // (иначе приложение упадет с IllegalArgumentException)
            // по дефолту лучше передавать иммютейбл так безопаснее
            // так как он запрещает менять интент
        )


        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_breaking_news)
            .setContentTitle(context.getString(R.string.new_articles_from_your_subscriptions))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setContentText(
                context.getString(
                    R.string.update_subscriptions,
                    topics.size,
                    topics.joinToString(", ")
                )
            )
            .build()
        notificationManager?.notify(
            NOTIFICATION_ID,
            notification
        )// на этом моменте надo пермишнс обявить
        // в манифесте
    }


    companion object {
        private const val CHANNEL_ID = "news_articles"
        private const val PENDING_INTENT_REQUEST_CODE_NOTIFICATION_ARTICLE = 1
        private const val NOTIFICATION_ID = 1
    }
}