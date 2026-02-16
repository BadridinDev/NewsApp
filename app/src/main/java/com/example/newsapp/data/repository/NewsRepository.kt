package com.example.newsapp.data.repository

import android.content.Context
import com.example.newsapp.BuildConfig
import com.example.newsapp.data.local.DatabaseProvider
import com.example.newsapp.data.mappers.toEntity
import com.example.newsapp.data.mappers.toUi
import com.example.newsapp.data.network.NetworkModule
import com.example.newsapp.ui.model.ArticleUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepository(context: Context) {

    private val dao = DatabaseProvider.get(context).articleDao()

    // Кэш: UI подписывается и сразу видит данные из Room
    fun observeTopHeadlines(): Flow<List<ArticleUi>> {
        return dao.observeAll().map { entities ->
            entities.map { it.toUi() }
        }
    }

    // Обновление: сеть -> сохранить в Room
    suspend fun refreshTopHeadlines() {
        val response = NetworkModule.api.topHeadlines(apiKey = BuildConfig.NEWS_API_KEY)

        val entities = response.articles
            .orEmpty()
            .map { it.toEntity() }
            .filter { it.url.isNotBlank() } // url = primary key, без него нельзя

        // ВАЖНО: не убиваем кэш, если сеть вернула пусто
        if (entities.isEmpty()) return

        // Перезаписываем кэш (как в ТЗ)
        dao.clear()
        dao.insertAll(entities)
    }

    // Search (часть 7): без кэша, просто вернуть список для UI
    suspend fun search(query: String): List<ArticleUi> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()

        val response = NetworkModule.api.search(
            query = q,
            apiKey = BuildConfig.NEWS_API_KEY
        )

        return response.articles
            .orEmpty()
            .map { it.toEntity() }
            .filter { it.url.isNotBlank() }
            .map { it.toUi() }
    }
}
