package com.harshcode.newsly.presentation.news_navigator

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.harshcode.newsly.R
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.presentation.bookmark.BookmarkScreen
import com.harshcode.newsly.presentation.bookmark.BookmarkViewModel
import com.harshcode.newsly.presentation.details.DetailsEvent
import com.harshcode.newsly.presentation.details.DetailsScreen
import com.harshcode.newsly.presentation.details.DetailsViewModel
import com.harshcode.newsly.presentation.home.HomeScreen
import com.harshcode.newsly.presentation.home.HomeViewModel
import com.harshcode.newsly.presentation.navgraph.Route
import com.harshcode.newsly.presentation.news_navigator.components.BottomNavigationItem
import com.harshcode.newsly.presentation.news_navigator.components.NewsBottomNavigation
import com.harshcode.newsly.presentation.search.SearchScreen
import com.harshcode.newsly.presentation.search.SearchViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun NewsNavigator() {

    val bottomNavigationItems = remember {
        listOf(
            BottomNavigationItem(icon = R.drawable.ic_home, text = "Home"),
            BottomNavigationItem(icon = R.drawable.ic_search, text = "Search"),
            BottomNavigationItem(icon = R.drawable.ic_bookmark, text = "Bookmark")
        )
    }

    val navController = rememberNavController()
    val backStackState = navController.currentBackStackEntryAsState().value
    var selectedItem by rememberSaveable {
        mutableIntStateOf(0)
    }

    selectedItem = when (backStackState?.destination?.route) {
        Route.HomeScreen.route -> 0
        Route.SearchScreen.route -> 1
        Route.BookmarkScreen.route -> 2
        else -> 0
    }

    val isBottomBarVisible = remember(key1 = backStackState) {
        backStackState?.destination?.route == Route.HomeScreen.route ||
                backStackState?.destination?.route == Route.SearchScreen.route ||
                backStackState?.destination?.route == Route.BookmarkScreen.route
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (isBottomBarVisible) {
                NewsBottomNavigation(
                    items = bottomNavigationItems,
                    selected = selectedItem,
                    onItemClicked = { index ->
                        when (index) {
                            0 -> navigateToTab(
                                navController = navController,
                                route = Route.HomeScreen.route
                            )

                            1 -> navigateToTab(
                                navController = navController,
                                route = Route.SearchScreen.route
                            )

                            2 -> navigateToTab(
                                navController = navController,
                                route = Route.BookmarkScreen.route
                            )
                        }
                    }
                )
            }
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = Route.HomeScreen.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Route.HomeScreen.route) {
                val viewModel: HomeViewModel = hiltViewModel()
                val articles = viewModel.news.collectAsLazyPagingItems()
                val savedArticles by viewModel.savedArticles.collectAsState()
                HomeScreen(
                    articles = articles,
                    savedArticles = savedArticles,
                    navigateToDetails = { article ->
                        navigateToDetails(navController = navController, article = article)
                    },
                    navigateToSearch = {
                        navigateToTab(
                            navController = navController,
                            route = Route.SearchScreen.route
                        )
                    },
                    event = viewModel::event,
                )
            }

            composable(Route.SearchScreen.route) {
                val viewModel: SearchViewModel = hiltViewModel()
                val state = viewModel.state.value
                val savedArticles by viewModel.savedArticles.collectAsState()

                SearchScreen(
                    state = state,
                    savedArticles = savedArticles,
                    event = viewModel::onEvent,
                    navigateToDetails = { article ->
                        navigateToDetails(navController = navController, article = article)
                    }
                )
            }

            composable(Route.DetailsScreen.route) {
                val viewModel: DetailsViewModel = hiltViewModel()
                if (viewModel.sideEffect != null) {
                    Toast.makeText(LocalContext.current, viewModel.sideEffect, Toast.LENGTH_SHORT)
                        .show()
                    viewModel.onEvent(DetailsEvent.RemoveSideEffect)
                }
                navController.previousBackStackEntry?.savedStateHandle?.get<Article?>("article")
                    ?.let { article ->
                        DetailsScreen(
                            article = article,
                            event = viewModel::onEvent,
                            navigateUp = { navController.navigateUp() },
                            onSummaryClicked = {
                                viewModel.sendMessage(
                                    "Provide a summary of the following news article in 5 lines:\n\n" +
                                            "Title: ${article.title}\n" +
                                            "Description: ${article.description}\n" +
                                            "Content: ${article.content}"
                                )
                            },
                            on5ImportantPointsClicked = {
                                viewModel.sendMessage(
                                    "Provide 5 important points from the following news article:\n\n" +
                                            "Title: ${article.title}\n" +
                                            "Description: ${article.description}\n" +
                                            "Content: ${article.content}"
                                )
                            },
                            aiResponse = viewModel.aiResponse,
                            isAiLoading = viewModel.isAiLoading,
                            isTtsSpeaking = viewModel.isTtsSpeaking,
                            isTtsPaused = viewModel.isTtsPaused,
                            onTtsPlayClick = viewModel::startSpeaking,
                            onTtsPauseClick = viewModel::pauseSpeaking,
                            onTtsResumeClick = viewModel::resumeSpeaking,
                            onTtsStopClick = viewModel::stopSpeaking
                        )
                    }
            }

            composable(Route.BookmarkScreen.route) {
                val viewModel: BookmarkViewModel = hiltViewModel()
                val state = viewModel.state.value
                BookmarkScreen(
                    state = state,
                    navigateToDetails = { article ->
                        navigateToDetails(navController = navController, article = article)
                    },
                    onDeleteArticle = { article ->
                        viewModel.deleteArticle(article)
                    }
                )
            }
        }
    }
}

fun navigateToTab(navController: NavController, route: String) {
    navController.navigate(route = route) {
        navController.graph.startDestinationRoute?.let { homeScreen ->
            popUpTo(homeScreen) {
                saveState = true
            }
            restoreState = true
            launchSingleTop = true
        }
    }
}

fun navigateToDetails(navController: NavController, article: Article) {
    navController.currentBackStackEntry?.savedStateHandle?.set("article", article)
    navController.navigate(route = Route.DetailsScreen.route)
}