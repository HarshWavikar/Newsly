package com.harshcode.newsly.presentation.bookmark

import com.harshcode.newsly.domain.model.Article

data class BookmarkState(
    val articles: List<Article> = emptyList()
)
