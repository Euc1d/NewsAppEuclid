    package com.example.newsappeuclid.data.remote.dto

    import kotlinx.serialization.SerialName
    import kotlinx.serialization.Serializable

    @Serializable
    data class NewsResponseDto(
        @SerialName("articles")
        val articles: List<ArticleDto> = listOf()
    )