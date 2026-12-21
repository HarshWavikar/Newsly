package com.harshcode.newsly.presentation.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.presentation.Dimens.MediumPadding
import com.harshcode.newsly.presentation.common.ArticleList
import com.harshcode.newsly.presentation.common.SearchBar

@Composable
fun SearchScreen(
    state: SearchState,
    savedArticles: List<Article> = emptyList(),
    event: (SearchEvent) -> Unit,
    navigateToDetails: (Article) -> Unit
) {
    val savedArticleUrls = remember(savedArticles) {
        savedArticles.map { it.url }.toSet()
    }
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxSize()
            .padding(MediumPadding)
    ) {
        SearchBar(
            modifier = Modifier.fillMaxWidth(),
            text = state.searchQuery,
            readOnly = false,
            onValueChange = { event(SearchEvent.UpdateQuery(it)) },
            onSearch = { event(SearchEvent.SearchNews) }
        )
        Spacer(modifier = Modifier.height(MediumPadding))
        state.articles?.let {
            val articles = it.collectAsLazyPagingItems()
            ArticleList(
                articles = articles,
                onArticleClick = { article ->
                    navigateToDetails(article)
                },
                saveRemoveArticle = { article ->
                    event(SearchEvent.UpsertDeleteArticle(article))
                },
                isArticleBookmarked = { article ->
                    savedArticleUrls.contains(article.url)
                }
            )
        }
    }
}