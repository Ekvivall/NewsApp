package com.ekvivall.news_app.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.ekvivall.news_app.data.api.NewsApiService
import com.ekvivall.news_app.data.local.NewsDatabase
import com.ekvivall.news_app.data.mapper.toDomain
import com.ekvivall.news_app.domain.model.Article
import com.ekvivall.news_app.domain.repository.NewsRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepositoryImpl @Inject constructor(
    private val apiService: NewsApiService, private val newsDatabase: NewsDatabase
) : NewsRepository {
    @OptIn(ExperimentalPagingApi::class)
    override fun getTopHeadlines(category: String): Flow<PagingData<Article>> {
        val pagingSourceFactory = { newsDatabase.articleDao().getArticlesPagingSource(category) }
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 10, // Start loading new ones when there are 10 items left
                enablePlaceholders = false
            ), remoteMediator = NewsRemoteMediator(
                category = category, apiService = apiService, newsDatabase = newsDatabase
            ), pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun searchNews(query: String): Flow<PagingData<Article>> {
        val pagingSourceFactory =
            { newsDatabase.articleDao().getArticlesPagingSource(category = query) }
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 10,
                enablePlaceholders = false
            ), remoteMediator = SearchRemoteMediator(
                query = query, apiService = apiService, newsDatabase = newsDatabase
            ), pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }
}
