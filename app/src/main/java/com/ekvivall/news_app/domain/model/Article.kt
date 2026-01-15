package com.ekvivall.news_app.domain.model

data class Article(
    val title: String,
    val description: String?,
    val urlToImage: String?,
    val source: String,
    val publishedAt: String,
    val url: String
)
