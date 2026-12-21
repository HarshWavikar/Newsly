package com.harshcode.newsly.domain.usecases.news

import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow

class GetArticles(private val newsRepository: NewsRepository) {
    operator fun invoke(): Flow<List<Article>>{
        return newsRepository.getArticles()
    }
}