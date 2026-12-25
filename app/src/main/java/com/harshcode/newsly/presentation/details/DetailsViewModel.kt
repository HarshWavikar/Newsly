package com.harshcode.newsly.presentation.details

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.harshcode.newsly.domain.model.Article
import com.harshcode.newsly.domain.usecases.news.NewsUseCases
import com.harshcode.newsly.util.Constants.GENERATIVE_AI_API_KEY
import com.harshcode.newsly.util.TTSManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val newsUseCases: NewsUseCases,
    private val ttsManager: TTSManager

) : ViewModel() {

    var sideEffect by mutableStateOf<String?>(null)
        private set

    var aiResponse by mutableStateOf<String?>(null)
        private set

    var isAiLoading by mutableStateOf(false)
        private set

    var isTtsSpeaking by mutableStateOf(false)
        private set

    var isTtsPaused by mutableStateOf(false)
        private set

    val generativeModel: GenerativeModel = GenerativeModel(
        modelName = "gemini-3.6-flash",
        apiKey = GENERATIVE_AI_API_KEY,
    )

    fun onEvent(event: DetailsEvent) {
        when (event) {
            is DetailsEvent.UpsertDeleteArticle -> {
                viewModelScope.launch {
                    val article = newsUseCases.getArticle(url = event.article.url)
                    if (article == null) {
                        upsertArticle(event.article)
                    } else {
                        deleteArticle(event.article)
                    }
                }
            }

            DetailsEvent.RemoveSideEffect -> {
                sideEffect = null
            }
        }
    }

    private suspend fun deleteArticle(article: Article) {
        newsUseCases.deleteArticle(article = article)
        sideEffect = "Article Removed ⛔️"
    }

    private suspend fun upsertArticle(article: Article) {
        newsUseCases.upsertArticle(article = article)
        sideEffect = "Article Saved ✅"
    }

    fun sendMessage(message: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    stopSpeaking()
                    isAiLoading = true
                    aiResponse = ""
                }

                val chat = generativeModel.startChat()
                chat.sendMessageStream(message).collect { chunk ->
                    withContext(Dispatchers.Main) {
                        aiResponse = (aiResponse ?: "") + chunk.text
                    }
                }

                withContext(Dispatchers.Main) {
                    isAiLoading = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("DETAILS_VIEW_MODEL", "sendMessage Error: ${e.message}", e)
                    sideEffect = "AI Error: ${e.localizedMessage ?: "Unknown error occurred"}"
                    isAiLoading = false
                }
            }
        }
    }

    fun startSpeaking() {
        aiResponse?.let {
            ttsManager.startSpeaking(it)
            isTtsSpeaking = true
            isTtsPaused = false
        }
    }

    fun pauseSpeaking() {
        ttsManager.pause()
        isTtsPaused = true
    }

    fun resumeSpeaking() {
        ttsManager.resume()
        isTtsPaused = false
    }

    fun stopSpeaking() {
        ttsManager.stop()
        isTtsSpeaking = false
        isTtsPaused = false
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.stop()
    }
}