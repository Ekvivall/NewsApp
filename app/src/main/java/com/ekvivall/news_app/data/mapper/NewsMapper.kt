package com.ekvivall.news_app.data.mapper

import com.ekvivall.news_app.data.model.ArticleDto
import com.ekvivall.news_app.domain.model.Article


fun ArticleDto.toDomain(): Article {
    return Article(
        title = this.title ?: "Без назви",
        description = this.description,
        urlToImage = this.urlToImage,
        source = this.source?.name ?: "Невідоме джерело",
        publishedAt = this.publishedAt ?: "",
        url = this.url ?: ""
    )
}