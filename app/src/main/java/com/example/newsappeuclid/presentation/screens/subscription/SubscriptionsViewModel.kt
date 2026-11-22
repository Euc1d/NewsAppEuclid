@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.newsappeuclid.presentation.screens.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsappeuclid.domain.entity.Article
import com.example.newsappeuclid.domain.usecases.subsctiption.AddSubscriptionsUseCase
import com.example.newsappeuclid.domain.usecases.subsctiption.ClearAllArticlesByTopicsUseCase
import com.example.newsappeuclid.domain.usecases.subsctiption.GetAllArticlesByTopicsUseCase
import com.example.newsappeuclid.domain.usecases.subsctiption.GetAllSubscriptionsUseCase
import com.example.newsappeuclid.domain.usecases.subsctiption.RemoveSubscriptionUseCase
import com.example.newsappeuclid.domain.usecases.subsctiption.UpdateAllArticlesForAllSubscriptionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val addSubscriptionsUseCase: AddSubscriptionsUseCase,
    private val clearAllArticlesByTopicsUseCase: ClearAllArticlesByTopicsUseCase,
    private val getAllArticlesByTopicsUseCase: GetAllArticlesByTopicsUseCase,
    private val getAllSubscriptionsUseCase: GetAllSubscriptionsUseCase,
    private val removeSubscriptionUseCase: RemoveSubscriptionUseCase,
    private val updateAllArticlesForAllSubscriptionsUseCase: UpdateAllArticlesForAllSubscriptionsUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(SubscriptionState())
    val state = _state.asStateFlow()

    init {
        observeSubscriptions()
        observeSelectedTopics()
    }

    fun processCommands(command: SubscriptionsCommands) {
        when (command) {
            SubscriptionsCommands.AddSubscription -> {
                viewModelScope.launch {
                    _state.update { prev ->
                        val article = state.value.query.trim()
                        addSubscriptionsUseCase(article)
                        prev.copy(query = "")
                    }
                }
            }
            SubscriptionsCommands.ClearArticles -> {
                viewModelScope.launch {
                    val topics = state.value.selectedTopics
                    clearAllArticlesByTopicsUseCase(topics)
                }
            }
            is SubscriptionsCommands.InputQuery -> {
                _state.update { prev ->
                    prev.copy(query = command.query)
                }
            }
            SubscriptionsCommands.RefreshData -> {
                if (state.value.isRefreshing) return
                viewModelScope.launch {
                    _state.update { it.copy(isRefreshing = true) }
                    try {
                        updateAllArticlesForAllSubscriptionsUseCase()
                    } finally {
                        _state.update { it.copy(isRefreshing = false) }
                    }
                }
            }
            is SubscriptionsCommands.RemoveSubscription -> {
                viewModelScope.launch {
                    removeSubscriptionUseCase(command.topic)
                }
            }
            is SubscriptionsCommands.ToggleTopicSelection -> {
                _state.update { prevState ->
                    val subs = state.value.subscriptionList.toMutableMap()
                    val isToggle = subs[command.topic] ?: false
                    subs[command.topic] = !isToggle
                    prevState.copy(subscriptionList = subs)
                }
            }
        }
    }

    private fun observeSelectedTopics() {
        state.map {
            it.selectedTopics
        }.distinctUntilChanged()
            .flatMapLatest { getAllArticlesByTopicsUseCase(it) }
            .onEach {
                _state.update { prevState ->
                    prevState.copy(articles = it)
                }
            }.launchIn(viewModelScope)
    }

    private fun observeSubscriptions() {
        getAllSubscriptionsUseCase()
            .onEach { subscription ->
                _state.update { previousState ->
                    val updatedState = subscription.associateWith { topic ->
                        previousState.subscriptionList[topic] ?: true
                    }
                    previousState.copy(subscriptionList = updatedState)
                }
            }.launchIn(viewModelScope)
    }
}

data class SubscriptionState(
    val query: String = "",
    val subscriptionList: Map<String, Boolean> = mapOf(),
    val articles: List<Article> = listOf(),
    val isRefreshing: Boolean = false
) {
    val selectedTopics: List<String>
        get() = subscriptionList.filter { it.value }.map { it.key }

    val subscribeButtonEnabled: Boolean
        get() = query.isNotBlank()
}

sealed interface SubscriptionsCommands {
    data class InputQuery(val query: String) : SubscriptionsCommands

    data object AddSubscription : SubscriptionsCommands

    data object RefreshData : SubscriptionsCommands

    data object ClearArticles : SubscriptionsCommands

    data class ToggleTopicSelection(val topic: String) : SubscriptionsCommands

    data class RemoveSubscription(val topic: String) : SubscriptionsCommands
}