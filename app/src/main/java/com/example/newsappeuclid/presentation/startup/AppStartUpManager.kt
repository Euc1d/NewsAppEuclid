package com.example.newsappeuclid.presentation.startup

import com.example.newsappeuclid.domain.usecases.subsctiption.StartRefreshDataUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton


//6
@Singleton
class AppStartUpManager @Inject constructor(
    private val startRefreshDataUseCase: StartRefreshDataUseCase
) {
    val scope = CoroutineScope(Dispatchers.IO)

    fun startRefreshData(){
        scope.launch {
            startRefreshDataUseCase()
        }
    }
}