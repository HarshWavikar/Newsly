package com.harshcode.newsly.domain.usecases.news

import com.harshcode.newsly.data.local.NewsDao
import com.harshcode.newsly.domain.model.Article

class UpsertArticle(private val newsDao: NewsDao) {
    suspend operator fun invoke(article: Article) {
        newsDao.upsert(article = article)
    }
}