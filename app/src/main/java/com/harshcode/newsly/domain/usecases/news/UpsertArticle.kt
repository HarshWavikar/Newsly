package com.harshcode.newsly.domain.usecases.news

import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.domain.repository.NewsRepository

class UpsertArticle(private val newsRepository: NewsRepository) {
    suspend operator fun invoke(article: Article) {
        newsRepository.upsertArticle(article = article)
    }
}