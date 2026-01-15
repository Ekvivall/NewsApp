package com.ekvivall.news_app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ekvivall.news_app.data.local.entity.ArticleEntity

@Database(
    entities = [ArticleEntity::class], version = 1, exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
}