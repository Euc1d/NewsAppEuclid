package com.example.newsappeuclid.domain.usecases.subsctiption

import com.example.newsappeuclid.domain.mapper.toRefreshConfig
import com.example.newsappeuclid.domain.repository.NewsRepository
import com.example.newsappeuclid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

//5
class StartRefreshDataUseCase @Inject constructor(
    private val newsRepository: NewsRepository,
    private val settingsRepository: SettingsRepository
) {

    suspend operator fun invoke(){
            settingsRepository.getSettings()
                .map { it.toRefreshConfig() }
                .distinctUntilChanged()
                .onEach { newsRepository.startRefreshData(it) }
                .collect()
    }
}