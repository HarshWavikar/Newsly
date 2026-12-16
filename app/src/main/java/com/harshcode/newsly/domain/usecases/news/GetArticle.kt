package com.harshcode.newsly.domain.usecases.news

import com.harshcode.newsly.data.local.NewsDao
import com.harshcode.newsly.domain.model.Article

class GetArticle(private val newsDao: NewsDao) {
    suspend operator fun invoke(url: String): Article?{
       return newsDao.getArticle(url)
    }
}