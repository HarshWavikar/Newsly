package com.harshcode.newsly.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import coil.compose.AsyncImage
import com.harshcode.newsly.R
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.presentation.Dimens.MediumPadding
import com.harshcode.newsly.presentation.Dimens.SmallPadding1
import com.harshcode.newsly.presentation.Dimens.SmallPadding2
import com.harshcode.newsly.presentation.common.ArticleList
import com.harshcode.newsly.presentation.common.SearchBar
import com.harshcode.newsly.util.formatAgo

data class TopStory(
    val title: String,
    val imageUrl: String?,
    val source: String,
    val publishedAt: String,
    val url: String
)

@Composable
fun HomeScreen(
    articles: LazyPagingItems<Article>,
    savedArticles: List<Article> = emptyList(),
    navigateToDetails: (Article) -> Unit,
    navigateToSearch: () -> Unit,
    event: (HomeEvents) -> Unit
) {
    val savedArticleUrls = remember(savedArticles) {
        savedArticles.map { it.url }.toSet()
    }
    val topStories = (0 until minOf(articles.itemCount, 4))
        .mapNotNull { index -> articles[index] }
        .filter {
            !it.urlToImage.isNullOrBlank() &&
                    it.title != "[Removed]" &&
                    !it.title.isNullOrBlank()
        }
        .map { article ->
            TopStory(
                title = article.title.orEmpty(),
                imageUrl = article.urlToImage,
                source = article.source.name.orEmpty(),
                publishedAt = article.publishedAt.formatAgo(),
                url = article.url
            )
        }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = SmallPadding2)
            .statusBarsPadding()
    ) {

        Image(
            painter = painterResource(if (isSystemInDarkTheme()) R.drawable.newsly_dark else R.drawable.newsly_light),
            contentDescription = null,
//            modifier = Modifier.width(150.dp).height(30.dp).padding(horizontal = MediumPadding1)
            modifier = Modifier.height(25.dp)
        )
        Spacer(modifier = Modifier.height(SmallPadding2))

        SearchBar(
            modifier = Modifier,
            text = "Search News",
            readOnly = true,
            onClick = {
                navigateToSearch()
            },
            onValueChange = {},
            onSearch = {}
        )
        Spacer(modifier = Modifier.height(MediumPadding))

        when {
            articles.loadState.refresh is LoadState.Loading &&
                    topStories.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            }

            articles.loadState.refresh is LoadState.Error -> {
                Text("Unable to load top stories")
            }

            topStories.isNotEmpty() -> {
                TopStoriesCarousel(
                    stories = topStories,
                    onStoryClick = { }
                )
            }
        }

        Spacer(modifier = Modifier.height(MediumPadding))

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Latest News",
            color = colorResource(R.color.text_title),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(SmallPadding1))

        ArticleList(
            articles = articles,
            onArticleClick = {
                navigateToDetails(it)
            },
            saveRemoveArticle = {
                event(HomeEvents.UpsertDeleteArticle(it))
            },
            isArticleBookmarked = { article ->
                savedArticleUrls.contains(article.url)
            }
        )
    }
}

@Composable
fun TopStoriesCarousel(
    stories: List<TopStory>,
    modifier: Modifier = Modifier,
    onStoryClick: (TopStory) -> Unit = {}
) {
    val topStories = stories.take(4)

    if (topStories.isEmpty()) return

    val pagerState = rememberPagerState(
        pageCount = { topStories.size }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            pageSpacing = 12.dp
        ) { page ->

            val story = topStories[page]

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        onStoryClick(story)
                    }
            ) {

                // News image
                AsyncImage(
                    model = story.imageUrl,
                    contentDescription = story.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                // Story content
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 26.dp)
                ) {

                    // Top Story badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Color(0xFF6B367D).copy(alpha = 0.9f)
                            )
                            .padding(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = "Top Story",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // News headline
                    Text(
                        text = story.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 24.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Source and published time
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = story.source,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )

                        Text(
                            text = "  •  ",
                            color = Color.LightGray
                        )

                        Text(
                            text = story.publishedAt,
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Page indicator overlay
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(topStories.size) { index ->

                val selected = pagerState.currentPage == index

                Box(
                    modifier = Modifier
                        .width(if (selected) 32.dp else 24.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) Color(0xFFB45BEA)
                            else Color.White.copy(alpha = 0.6f)
                        )
                )
            }
        }
    }
}