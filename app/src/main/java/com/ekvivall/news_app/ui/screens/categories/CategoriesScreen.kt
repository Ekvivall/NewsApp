package com.ekvivall.news_app.ui.screens.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.ekvivall.news_app.R
import com.ekvivall.news_app.ui.components.ErrorScreen
import com.ekvivall.news_app.ui.components.NewsCard
import com.ekvivall.news_app.ui.components.NewsTopBar
import retrofit2.HttpException
import java.io.IOException

@Composable
fun CategoriesScreen(viewModel: CategoriesViewModel = hiltViewModel()) {
    val news = viewModel.newsPagingFlow.collectAsLazyPagingItems()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val categories = viewModel.categories
    val uriHandler = LocalUriHandler.current
    Scaffold(topBar = {
        NewsTopBar(stringResource(id = R.string.nav_categories))
    }) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Horizontal menu of categories
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                items(categories) { (categoryKey, nameResId) ->
                    FilterChip(
                        selected = selectedCategory == categoryKey,
                        onClick = { viewModel.onCategorySelected(categoryKey) },
                        label = { Text(stringResource(id = nameResId)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )

                }
            }

            // Content
            val refreshState = news.loadState.refresh
            val isError = refreshState is LoadState.Error && news.itemCount == 0
            if (isError) {
                val error = (refreshState as LoadState.Error).error
                val messageResId = when (error) {
                    is IOException -> {
                        R.string.no_connection
                    }

                    is HttpException -> {
                        R.string.error_server
                    }

                    else -> {
                        R.string.unknown_error
                    }
                }

                ErrorScreen(
                    messageResId = messageResId,
                    onRetry = { news.retry() },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    if (refreshState is LoadState.Loading) {
                        item {
                            Box(
                                modifier = Modifier.fillParentMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    items(
                        count = news.itemCount,
                    ) { index ->
                        val item = news[index]
                        if (item != null) {
                            NewsCard(newsItem = item, onClick = {
                                uriHandler.openUri(item.url)
                            })
                        }
                    }

                    if (news.loadState.append is LoadState.Loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    if (news.loadState.append is LoadState.Error) {
                        item {
                            Button(
                                onClick = { news.retry() },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(16.dp)
                            ) {
                                Text(stringResource(R.string.loading_button))
                            }
                        }
                    }
                }
            }
        }

    }
}
