package com.ekvivall.news_app.data.repository

import android.util.Log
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
                LoadType.REFRESH -> 1
                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                LoadType.APPEND -> {
                    val lastItem = state.lastItemOrNull()
                    if (lastItem == null) {
                        1
                    } else {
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