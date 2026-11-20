package com.example.newsappeuclid.domain.usecases.subsctiption

import com.example.newsappeuclid.domain.entity.Article
import com.example.newsappeuclid.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllArticlesByTopicsUseCase
@Inject constructor(private val repository: NewsRepository){
     operator fun invoke(topics: List<String>): Flow<List<Article>> {
        return repository.getAllArticlesByTopics(topics)
    }
}