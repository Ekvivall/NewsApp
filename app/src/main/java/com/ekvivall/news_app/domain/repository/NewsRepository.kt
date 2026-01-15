package com.ekvivall.news_app.domain.repository

import androidx.paging.PagingData
import com.ekvivall.news_app.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface NewsRepository {
    fun getTopHeadlines(category: String): Flow<PagingData<Article>>

    fun searchNews(query: String): Flow<PagingData<Article>>
}