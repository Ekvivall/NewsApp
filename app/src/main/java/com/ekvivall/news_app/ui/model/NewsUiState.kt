package com.ekvivall.news_app.ui.model

data class NewsUiState(
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val source: String,
    val timeAgo: String,
    val url: String
)