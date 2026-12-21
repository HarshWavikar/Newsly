package com.harshcode.newsly.domain.usecases.news

import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.domain.repository.NewsRepository

class GetArticle(private val newsRepository: NewsRepository) {
    suspend operator fun invoke(url: String): Article?{
       return newsRepository.getArticle(url)
    }
}