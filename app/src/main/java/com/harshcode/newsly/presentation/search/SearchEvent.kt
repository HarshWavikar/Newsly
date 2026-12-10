package com.harshcode.newsly.presentation.search

sealed class SearchEvent {
    data class UpdateQuery(val searchQuery: String) : SearchEvent()
    data object SearchNews : SearchEvent()
}