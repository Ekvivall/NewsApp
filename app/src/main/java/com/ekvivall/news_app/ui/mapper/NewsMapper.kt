package com.ekvivall.news_app.ui.mapper

import android.text.format.DateUtils
import com.ekvivall.news_app.domain.model.Article
import com.ekvivall.news_app.ui.model.NewsUiState
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

fun Article.toUiState(): NewsUiState {
    return NewsUiState(
        title = this.title,
        description = this.description,
        imageUrl = this.urlToImage,
        source = this.source,
        timeAgo = formatTime(this.publishedAt),
        url = this.url
    )
}

// publishedAt": "2026-01-15T06:00:10Z",
private fun formatTime(publishedAt: String?): String {
    if (publishedAt.isNullOrEmpty()) return ""
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val date = sdf.parse(publishedAt)
        val timeInMs = date?.time ?: return ""
        DateUtils.getRelativeTimeSpanString(
            timeInMs, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
        ).toString()
    } catch (e: Exception) {
        ""
    }
}