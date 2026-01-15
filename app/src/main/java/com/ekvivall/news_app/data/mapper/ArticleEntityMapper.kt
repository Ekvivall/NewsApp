package com.ekvivall.news_app.data.mapper

import com.ekvivall.news_app.data.local.entity.ArticleEntity
import com.ekvivall.news_app.domain.model.Article

fun ArticleEntity.toDomain(): Article {
    return Article(
        title = this.title,
        description = this.description,
        urlToImage = this.urlToImage,
        url = this.url,
        source = this.source,
        publishedAt = this.publishedAt
    )
}

fun Article.toEntity(category: String): ArticleEntity {
    return ArticleEntity(
        url = this.url,
        title = this.title,
        description = this.description,
        urlToImage = this.urlToImage,
        source = this.source,
        publishedAt = this.publishedAt,
        category = category
    )
}