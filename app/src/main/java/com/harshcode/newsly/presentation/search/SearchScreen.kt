package com.harshcode.newsly.presentation.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import com.harshcode.newsly.R
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.presentation.Dimens.MediumPadding
import com.harshcode.newsly.presentation.common.ArticleList
import com.harshcode.newsly.presentation.common.SearchBar

@Composable
fun SearchScreen(
    state: SearchState,
    event: (SearchEvent) -> Unit,
    navigateToDetails: (Article) -> Unit
) {
    Box {
        Image(
            modifier = Modifier
                .fillMaxSize()
                .blur(40.dp),
            painter = painterResource(R.drawable.purple_bg),
            contentDescription = null,
            contentScale = ContentScale.Fit
        )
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
                    onArticleClick = {article ->
                        navigateToDetails(article)
                    }
                )
            }
        }
    }
}