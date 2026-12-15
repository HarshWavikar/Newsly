package com.harshcode.newsly.domain.usecases.news

import com.harshcode.newsly.data.local.NewsDao
import com.harshcode.newsly.domain.model.Article
import kotlinx.coroutines.flow.Flow

class GetArticles(private val newsDao: NewsDao) {
    operator fun invoke(): Flow<List<Article>>{
        return newsDao.getArticles()
    }
}