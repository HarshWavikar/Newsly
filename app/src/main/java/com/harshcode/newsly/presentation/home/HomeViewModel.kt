package com.harshcode.newsly.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.domain.usecases.news.NewsUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val newsUseCases: NewsUseCases
) : ViewModel() {

    val news = newsUseCases.getNews(
        sources = listOf("bbc-news", "abc-news", "al-jazeera-english")
    ).cachedIn(viewModelScope)

    val savedArticles = newsUseCases.getArticles().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    var sideEffect by mutableStateOf<String?>(null)
        private set

    fun event(event: HomeEvents) {
        when (event) {
            is HomeEvents.UpsertDeleteArticle -> {
                viewModelScope.launch {
                    val article = newsUseCases.getArticle(url = event.article.url)
                    if (article == null){
                        saveArticle(article = event.article)

                    }else{
                        deleteArticle(article = event.article)
                    }
                }
            }

            HomeEvents.RemoveSideEffect -> {
                sideEffect = null
            }
        }
    }

    private suspend fun saveArticle(article: Article) {
        newsUseCases.upsertArticle(article = article)
        sideEffect = "Article Saved ✅"
    }

    private suspend fun deleteArticle(article: Article) {
        newsUseCases.deleteArticle(article = article)
        sideEffect = "Article Removed ⛔️"
    }
}