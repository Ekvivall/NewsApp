package com.ekvivall.news_app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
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
class HomeViewModel @Inject constructor(private val repository: NewsRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchTrigger = MutableStateFlow("")

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun searchNews() {
        _searchTrigger.value = _searchQuery.value
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val newsPagingFlow: Flow<PagingData<NewsUiState>> = _searchTrigger.flatMapLatest { query ->
        if (query.isBlank()) {
            repository.getTopHeadlines(category = "")
        } else {
            repository.searchNews(query)
        }
    }.map { pagingData ->
        pagingData.map { it.toUiState() }
    }.cachedIn(viewModelScope)
}