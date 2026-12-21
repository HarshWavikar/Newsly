package com.harshcode.newsly.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.presentation.Dimens.ExtraSmallPadding2
import com.harshcode.newsly.presentation.Dimens.MediumPadding1
import com.harshcode.newsly.presentation.Dimens.SmallPadding1

@Composable
fun ArticlesList(
    modifier: Modifier = Modifier,
    articles: List<Article>,
    onClick: (Article) -> Unit,
    saveRemoveArticle: (Article) -> Unit,
    isArticleBookmarked: (Article) -> Boolean = { true }
) {
    if (articles.isEmpty()) {
        EmptyScreen()
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(MediumPadding1),
        contentPadding = PaddingValues(all = ExtraSmallPadding2)
    ) {
        items(
            count = articles.size,
        ) {
            articles[it].let { article ->
                ArticleCard(
                    article = article,
                    onClick = { onClick(article) },
                    saveRemoveArticle = { article ->
                        saveRemoveArticle(article)
                    },
                    isBookmarked = isArticleBookmarked(article)
                )
            }
        }
    }

}

@Composable
fun ArticleList(
    modifier: Modifier = Modifier,
    articles: LazyPagingItems<Article>,
    onArticleClick: (Article) -> Unit,
    saveRemoveArticle: (Article) -> Unit,
    isArticleBookmarked: (Article) -> Boolean = { false }
) {
    val handlePagingResult = handlePagingResult(articles)
    if (handlePagingResult) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(SmallPadding1)
        ) {
            items(count = articles.itemCount) {
                articles[it]?.let { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article) },
                        saveRemoveArticle = { article ->
                            saveRemoveArticle(article)
                        },
                        isBookmarked = isArticleBookmarked(article)
                    )
                }
            }
        }
    }
}

@Composable
fun handlePagingResult(
    articles: LazyPagingItems<Article>
): Boolean {
    val loadState = articles.loadState
    val error = when {
        loadState.refresh is LoadState.Error -> loadState.refresh as LoadState.Error
        loadState.append is LoadState.Error -> loadState.append as LoadState.Error
        loadState.prepend is LoadState.Error -> loadState.prepend as LoadState.Error
        else -> null
    }

    return when {
        loadState.refresh is LoadState.Loading -> {
            ShimmerArticleCard()
            false
        }

        error != null -> {
            EmptyScreen(error = error)
            false
        }

        articles.itemCount == 0 -> {
            EmptyScreen(error = LoadState.Error(error = Throwable("")))
            false
        }

        else -> true
    }
}

@Composable
private fun ShimmerArticleCard() {
    Column(
        verticalArrangement = Arrangement.spacedBy(MediumPadding1)
    ) {
        repeat(times = 10) {
            ArticleCardShimmerEffect(modifier = Modifier.padding(horizontal = MediumPadding1))
        }
    }
}