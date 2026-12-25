package com.harshcode.newsly.di

import android.app.Application
import androidx.room.Room
import com.harshcode.newsly.data.local.NewsDao
import com.harshcode.newsly.data.local.NewsDatabase
import com.harshcode.newsly.data.local.NewsTypeConvertor
import com.harshcode.newsly.data.manager.LocalUserManagerImpl
import com.harshcode.newsly.data.remote.NewsApi
import com.harshcode.newsly.data.repository.NewsRepositoryImpl
import com.harshcode.newsly.domain.manager.LocalUserManager
import com.harshcode.newsly.domain.repository.NewsRepository
import com.harshcode.newsly.domain.usecases.app_entry.AppEntryUseCases
import com.harshcode.newsly.domain.usecases.app_entry.ReadAppEntry
import com.harshcode.newsly.domain.usecases.app_entry.SaveAppEntry
import com.harshcode.newsly.domain.usecases.news.DeleteArticle
import com.harshcode.newsly.domain.usecases.news.GetArticle
import com.harshcode.newsly.domain.usecases.news.GetArticles
import com.harshcode.newsly.domain.usecases.news.GetNews
import com.harshcode.newsly.domain.usecases.news.NewsUseCases
import com.harshcode.newsly.domain.usecases.news.SearchNews
import com.harshcode.newsly.domain.usecases.news.UpsertArticle
import com.harshcode.newsly.util.Constants.BASE_URL
import com.harshcode.newsly.util.Constants.NEWS_DATABASE_NAME
import com.harshcode.newsly.util.TTSManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
@Suppress("unused")
object AppModule {

    @Provides
    @Singleton
    fun provideLocalUserManager(
        application: Application
    ): LocalUserManager = LocalUserManagerImpl(application)

    @Provides
    @Singleton
    fun provideAppEntryUseCase(localUserManager: LocalUserManager) = AppEntryUseCases(
        readAppEntry = ReadAppEntry(userManager = localUserManager),
        saveAppEntry = SaveAppEntry(userManager = localUserManager)
    )

    @Provides
    @Singleton
    fun provideNewsApi(): NewsApi {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NewsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideNewsRepository(
        newsApi: NewsApi,
        newsDao: NewsDao
    ): NewsRepository =
        NewsRepositoryImpl(
            newsApi = newsApi,
            newsDao = newsDao
        )

    @Provides
    @Singleton
    fun provideNewsUseCases(newsRepository: NewsRepository) = NewsUseCases(
        getNews = GetNews(newsRepository = newsRepository),
        searchNews = SearchNews(newsRepository = newsRepository),
        upsertArticle = UpsertArticle(newsRepository = newsRepository),
        deleteArticle = DeleteArticle(newsRepository = newsRepository),
        getArticles = GetArticles(newsRepository = newsRepository),
        getArticle = GetArticle(newsRepository = newsRepository),
    )

    @Provides
    @Singleton
    fun provideNewsDatabase(
        application: Application
    ): NewsDatabase {
        return Room.databaseBuilder(
            context = application,
            klass = NewsDatabase::class.java,
            name = NEWS_DATABASE_NAME
        ).addTypeConverter(NewsTypeConvertor())
            .fallbackToDestructiveMigration(false)
            .build()
    }

    @Provides
    @Singleton
    fun provideNewsDao(newsDatabase: NewsDatabase): NewsDao = newsDatabase.newsDao

    @Provides
    @Singleton
    fun provideTTSManager(context: Application): TTSManager{
        return TTSManager(context = context)
    }
}