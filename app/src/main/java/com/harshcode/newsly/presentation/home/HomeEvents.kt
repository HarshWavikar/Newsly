package com.harshcode.newsly.presentation.home

import com.harshcode.newsly.domain.model.Article

sealed class HomeEvents{
    data class UpsertDeleteArticle(val article: Article): HomeEvents()
    data object RemoveSideEffect: HomeEvents()
}
