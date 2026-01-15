package com.ekvivall.news_app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ekvivall.news_app.domain.model.Article

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val url: String,
    val title: String,
    val description: String?,
    val urlToImage: String?,
    val source: String,
    val publishedAt: String,
    val category: String = "general"
)