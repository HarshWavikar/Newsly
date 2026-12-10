package com.harshcode.newsly.domain.usecases.news

import androidx.paging.PagingData
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow

class SearchNews(private val newsRepository: NewsRepository) {
    operator fun invoke(searchQuery: String, sources: List<String>): Flow<PagingData<Article>> {
           return newsRepository.searchNews(
                searchQuery = searchQuery,
                sources = sources
            )
    }
}