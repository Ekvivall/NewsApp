package com.ekvivall.news_app.ui.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.ekvivall.news_app.R
import com.ekvivall.news_app.domain.repository.NewsRepository
import com.ekvivall.news_app.ui.mapper.toUiState
import com.ekvivall.news_app.ui.model.NewsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@HiltViewModel
class CategoriesViewModel @Inject constructor(private val repository: NewsRepository) :
    ViewModel() {
    private val _selectedCategory = MutableStateFlow("general")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf(
        "general" to R.string.cat_general,
        "business" to R.string.cat_business,
        "entertainment" to R.string.cat_entertainment,
        "health" to R.string.cat_health,
        "science" to R.string.cat_science,
        "sports" to R.string.cat_sports,
        "technology" to R.string.cat_technology
    )

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val newsPagingFlow: Flow<PagingData<NewsUiState>> =
        _selectedCategory.flatMapLatest { category ->
                repository.getTopHeadlines(category)
            }.map { pagingData ->
                pagingData.map { article -> article.toUiState() }
            }.cachedIn(viewModelScope)
}