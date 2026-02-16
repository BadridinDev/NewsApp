package com.example.newsapp.data.mappers

import com.example.newsapp.data.local.entity.ArticleEntity
import com.example.newsapp.data.network.dto.ArticleDto
import com.example.newsapp.ui.model.ArticleUi

fun ArticleEntity.toUi(): ArticleUi = ArticleUi(
    title = title,
    subtitle = subtitle,
    description = description,
    imageUrl = imageUrl,
    url = url
)

fun ArticleDto.toEntity(): ArticleEntity {
    val sourceName = source?.name ?: "Unknown"
    val date = publishedAt ?: ""
    val subtitle = if (date.isBlank()) sourceName else "$sourceName • $date"

    return ArticleEntity(
        url = url ?: "",
        title = title ?: "(no title)",
        subtitle = subtitle,
        description = description ?: "",
        imageUrl = urlToImage
    )
}
