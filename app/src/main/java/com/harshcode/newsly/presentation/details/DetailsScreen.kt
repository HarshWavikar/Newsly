package com.harshcode.newsly.presentation.details

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.harshcode.newsly.R
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.presentation.Dimens.ExtraSmallPadding2
import com.harshcode.newsly.presentation.Dimens.MediumPadding
import com.harshcode.newsly.presentation.Dimens.MediumPadding1
import com.harshcode.newsly.presentation.Dimens.SmallIconSize
import com.harshcode.newsly.presentation.Dimens.SmallPadding1
import com.harshcode.newsly.presentation.Dimens.SmallPadding2
import com.harshcode.newsly.presentation.details.components.AiButton
import com.harshcode.newsly.presentation.details.components.DetailsTopBar
import com.harshcode.newsly.util.formatAgo

@Composable
fun DetailsScreen(
    article: Article,
    aiResponse: String?,
    isAiLoading: Boolean,
    isTtsSpeaking: Boolean,
    isTtsPaused: Boolean,
    event: (DetailsEvent) -> Unit,
    navigateUp: () -> Unit,
    onSummaryClicked: () -> Unit,
    on5ImportantPointsClicked: () -> Unit,
    onTtsPlayClick: () -> Unit,
    onTtsPauseClick: () -> Unit,
    onTtsResumeClick: () -> Unit,
    onTtsStopClick: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        DetailsTopBar(
            onBrowsingClick = {
                Intent(Intent.ACTION_VIEW).also {
                    it.data = article.url.toUri()
                    if (it.resolveActivity(context.packageManager) != null) {
                        context.startActivity(it)
                    }
                }
            },
            onShareClick = {
                Intent(Intent.ACTION_SEND).also {
                    it.putExtra(Intent.EXTRA_TEXT, article.url)
                    it.type = "text/plain"
                    if (it.resolveActivity(context.packageManager) != null) {
                        context.startActivity(it)
                    }
                }
            },
            onBookmarkClick = {
                event(DetailsEvent.UpsertDeleteArticle(article = article))
            },
            onBackClick = navigateUp,
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = MediumPadding,
                top = MediumPadding,
                end = MediumPadding,
            )
        ) {
            item {
                AsyncImage(
                    model = ImageRequest.Builder(context = context).data(article.urlToImage)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(MediumPadding))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = article.source.name.orEmpty(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colorResource(R.color.body)
                    )
                    Spacer(modifier = Modifier.width(SmallPadding2))
                    Icon(
                        painter = painterResource(R.drawable.ic_time),
                        contentDescription = null,
                        modifier = Modifier.size(SmallIconSize),
                        tint = colorResource(R.color.body)
                    )
                    Spacer(modifier = Modifier.width(ExtraSmallPadding2))
                    Text(
                        text = article.publishedAt.formatAgo(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colorResource(R.color.body)
                    )
                }

                Spacer(modifier = Modifier.height(MediumPadding))

                article.title?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorResource(R.color.text_title)
                    )
                }

                Spacer(modifier = Modifier.height(SmallPadding1))

                article.content?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(R.color.body)
                    )
                }

                Text(
                    modifier = Modifier.clickable {
                        Intent(Intent.ACTION_VIEW).also {
                            it.data = article.url.toUri()
                            if (it.resolveActivity(context.packageManager) != null) {
                                context.startActivity(it)
                            }
                        }
                    },
                    text = "Read more >",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.readMore)
                )

                Spacer(modifier = Modifier.height(SmallPadding2))

                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AiButton(
                        text = "Summary of Article",
                        description = "Get a quick overview of this news.",
                        icon = Icons.Outlined.Summarize,
                        onClick = { onSummaryClicked() }
                    )

                    Spacer(modifier = Modifier.height(SmallPadding1))

                    AiButton(
                        text = "5 important points of Article",
                        description = "Key takeaways at a glance.",
                        icon = Icons.Outlined.StarBorder,
                        onClick = { on5ImportantPointsClicked() }
                    )

                    if (isAiLoading) {
                        val composition by rememberLottieComposition(
                            LottieCompositionSpec.RawRes(R.raw.loading)
                        )
                        Spacer(modifier = Modifier.height(MediumPadding1))
                        LottieAnimation(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier
                                .height(180.dp)
                                .fillMaxWidth()
                        )
                        Text(
                            text = "AI is thinking...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.body)
                        )
                    }

                    aiResponse?.let {
                        if (it.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(MediumPadding1))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isTtsSpeaking) {
                                    IconButton(onClick = onTtsPlayClick) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play",
                                            tint = colorResource(id = R.color.body)
                                        )
                                    }
                                } else {
                                    if (isTtsPaused) {
                                        IconButton(onClick = onTtsResumeClick) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Resume",
                                                tint = colorResource(id = R.color.body)
                                            )
                                        }
                                    } else {
                                        IconButton(onClick = onTtsPauseClick) {
                                            Icon(
                                                imageVector = Icons.Default.Pause,
                                                contentDescription = "Pause",
                                                tint = colorResource(id = R.color.body)
                                            )
                                        }
                                    }
                                    IconButton(onClick = onTtsStopClick) {
                                        Icon(
                                            imageVector = Icons.Default.Stop,
                                            contentDescription = "Stop",
                                            tint = colorResource(id = R.color.body)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "AI Response:",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorResource(R.color.text_title)
                            )
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorResource(R.color.body),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

//@Preview(showBackground = true)
//@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
//@Composable
//private fun DetailsScreenPreview() {
//    NewslyTheme(dynamicColor = false) {
//        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
//            DetailsScreen(
//                article = Article(
//                    author = "",
//                    title = "Coinbase says Apple blocked its last app release on NFTs in Wallet ... - CryptoSaurus",
//                    description = "Coinbase says Apple blocked its last app release on NFTs in Wallet ... - CryptoSaurus",
//                    content = "We use cookies and data to Deliver and maintain Google services Track outages and protect against spam, fraud, and abuse Measure audience engagement and site statistics to unde… [+1131 chars]",
//                    publishedAt = "2023-06-16T22:24:33Z",
//                    source = Source(
//                        id = "", name = "bbc"
//                    ),
//                    url = "https://consent.google.com/ml?continue=https://news.google.com/rss/articles/CBMiaWh0dHBzOi8vY3J5cHRvc2F1cnVzLnRlY2gvY29pbmJhc2Utc2F5cy1hcHBsZS1ibG9ja2VkLWl0cy1sYXN0LWFwcC1yZWxlYXNlLW9uLW5mdHMtaW4td2FsbGV0LXJldXRlcnMtY29tL9IBAA?oc%3D5&gl=FR&hl=en-US&cm=2&pc=n&src=1",
//                    urlToImage = "https://media.wired.com/photos/6495d5e893ba5cd8bbdc95af/191:100/w_1280,c_limit/The-EU-Rules-Phone-Batteries-Must-Be-Replaceable-Gear-2BE6PRN.jpg"
//                ),
//                event = {},
//                navigateUp = {},
//                onSummaryClicked = {},
//                on5ImportantPointsClicked = {},
//                aiResponse = TODO(),
//                isAiLoading = TODO(),
//                isTtsSpeaking = TODO(),
//                isTtsPaused = TODO(),
//                onTtsPlayClick = TODO(),
//                onTtsPauseClick = TODO(),
//                onTtsResumeClick = TODO(),
//                onTtsStopClick = TODO(),
//            )
//        }
//    }
//}