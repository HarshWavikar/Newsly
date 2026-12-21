package com.harshcode.newsly.presentation.search

import com.harshcode.newsly.domain.model.Article

sealed class SearchEvent {
    data class UpdateQuery(val searchQuery: String) : SearchEvent()
    data object SearchNews : SearchEvent()
    data class UpsertDeleteArticle(val article: Article) : SearchEvent()
}