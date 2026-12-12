package com.harshcode.newsly.presentation.details

sealed class DetailsEvent {
    object SaveArticleEvent: DetailsEvent()
}