package com.ekvivall.news_app.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.ekvivall.news_app.data.api.NewsApiService
import com.ekvivall.news_app.data.local.NewsDatabase
import com.ekvivall.news_app.data.local.entity.ArticleEntity
import com.ekvivall.news_app.data.mapper.toDomain
import com.ekvivall.news_app.data.mapper.toEntity
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class NewsRemoteMediator(
    private val category: String,
    private val apiService: NewsApiService,
    private val newsDatabase: NewsDatabase
) : RemoteMediator<Int, ArticleEntity>() {

    override suspend fun load(
        loadType: LoadType, state: PagingState<Int, ArticleEntity>
    ): MediatorResult {
        return try {
            val loadKey = when (loadType) {
                LoadType.REFRESH -> 1 // First load or swipe to refresh
                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true) // not process scrolling up
                LoadType.APPEND -> {
                    // Scroll down: take the last element. If there is none, it is the first page.
                    val lastItem = state.lastItemOrNull()
                    if (lastItem == null) {
                        1
                    } else {
                        // Calculate the number of the next page based on the number of pages loaded
                        state.pages.size + 1
                    }
                }
            }
            val response = apiService.getTopHeadlines(
                category = category.ifEmpty { null },
                page = loadKey,
                pageSize = state.config.pageSize
            )
            if (response.isSuccessful) {
                val articlesDto = response.body()?.articles ?: emptyList()
                val endOfPaginationReached = articlesDto.isEmpty()
                newsDatabase.withTransaction {
                    // If this is a refresh, delete old data to show fresh data
                    if (loadType == LoadType.REFRESH) {
                        newsDatabase.articleDao().clearCategory(category)
                    }

                    val entities = articlesDto.map { dto -> dto.toDomain().toEntity(category) }
                    newsDatabase.articleDao().insertAll(entities)
                }
                MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
            } else {
                MediatorResult.Error(HttpException(response))
            }
        } catch (e: IOException) {
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            MediatorResult.Error(e)
        }
    }

}