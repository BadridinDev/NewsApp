package com.example.newsapp.ui.model

data class ArticleUi(
    val title: String,
    val subtitle: String,
    val description: String,
    val imageUrl: String? = null,
    val url: String
)
