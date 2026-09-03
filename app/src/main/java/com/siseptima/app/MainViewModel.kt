package com.siseptima.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.siseptima.app.ai.ClaudeClient
import com.siseptima.app.ai.ClaudeResult
import com.siseptima.app.ai.ReplyOption
import com.siseptima.app.ai.SuggestionRepository
import com.siseptima.app.data.SecureStore
import com.siseptima.app.speech.SpeechRecognitionManager
import com.siseptima.app.speech.TextToSpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SuggestionUi(
    val option: ReplyOption,
    val progress: Float = 0f,
    val isSpeaking: Boolean = false
)

data class MainUiState(
    val isListening: Boolean = false,
    val isMuted: Boolean = false,
    val heardText: String = "",
    val suggestions: List<SuggestionUi> = emptyList(),
    val isLoadingSuggestions: Boolean = false,
    val errorMessage: String? = null,
    val showKeyboardMode: Boolean = false,
    val typedText: String = "",
    val hasApiKey: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val secureStore = SecureStore.getInstance(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState

    private var speechManager: SpeechRecognitionManager? = null
    private val ttsManager = TextToSpeechManager(application)

    init {
        refreshHasApiKey()
    }

    fun refreshHasApiKey() {
        _uiState.update { it.copy(hasApiKey = secureStore.hasApiKey()) }
    }

    fun onMicPermissionGranted() {
        if (speechManager == null) {
            speechManager = SpeechRecognitionManager(
                context = getApplication(),
                onResult = { text -> onHeardText(text) },
                onListeningChanged = { listening -> _uiState.update { it.copy(isListening = listening) } },
                onError = { message -> _uiState.update { it.copy(errorMessage = message) } }
            )
        }
        if (!_uiState.value.isMuted && !_uiState.value.showKeyboardMode) {
            speechManager?.start()
        }
    }

    private fun onHeardText(text: String) {
        _uiState.update { it.copy(heardText = text) }
        requestSuggestions(text)
    }

    private fun requestSuggestions(heardText: String) {
        if (!secureStore.hasApiKey()) {
            _uiState.update { it.copy(errorMessage = "Configurá tu clave de API de Claude en Ajustes.") }
            return
        }
        _uiState.update { it.copy(isLoadingSuggestions = true, errorMessage = null) }
        viewModelScope.launch {
            val repository = SuggestionRepository(ClaudeClient(secureStore.apiKey))
            when (val result = repository.generateReplyOptions(heardText, secureStore.userProfile)) {
                is ClaudeResult.Success -> _uiState.update {
                    it.copy(
                        isLoadingSuggestions = false,
                        suggestions = result.value.map { option -> SuggestionUi(option) }
                    )
                }
                is ClaudeResult.Failure -> _uiState.update {
                    it.copy(isLoadingSuggestions = false, errorMessage = result.message)
                }
            }
        }
    }

    fun regenerateSuggestions() {
        val heard = _uiState.value.heardText
        if (heard.isNotBlank()) requestSuggestions(heard)
    }

    fun toggleMute() {
        val nowMuted = !_uiState.value.isMuted
        _uiState.update { it.copy(isMuted = nowMuted) }
        if (nowMuted) {
            speechManager?.stop()
        } else if (!_uiState.value.showKeyboardMode) {
            speechManager?.start()
        }
    }

    fun enterKeyboardMode() {
        speechManager?.stop()
        _uiState.update { it.copy(showKeyboardMode = true) }
    }

    fun exitKeyboardMode() {
        _uiState.update { it.copy(showKeyboardMode = false, typedText = "") }
        if (!_uiState.value.isMuted) {
            speechManager?.start()
        }
    }

    fun onTypedTextChange(text: String) {
        _uiState.update { it.copy(typedText = text) }
    }

    fun speakSuggestion(index: Int) {
        val suggestion = _uiState.value.suggestions.getOrNull(index) ?: return
        markSpeaking(index, true)
        ttsManager.speak(
            text = suggestion.option.text,
            onProgress = { progress -> updateProgress(index, progress) },
            onDone = { markSpeaking(index, false) }
        )
    }

    fun speakTypedText() {
        val text = _uiState.value.typedText
        if (text.isBlank()) return
        ttsManager.speak(text = text, onProgress = {}, onDone = {})
        _uiState.update { it.copy(typedText = "") }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun markSpeaking(index: Int, speaking: Boolean) {
        _uiState.update { state ->
            state.copy(
                suggestions = state.suggestions.mapIndexed { i, item ->
                    if (i == index) item.copy(isSpeaking = speaking, progress = if (speaking) 0f else item.progress)
                    else item
                }
            )
        }
    }

    private fun updateProgress(index: Int, progress: Float) {
        _uiState.update { state ->
            state.copy(
                suggestions = state.suggestions.mapIndexed { i, item ->
                    if (i == index) item.copy(progress = progress) else item
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager?.destroy()
        ttsManager.destroy()
    }
}
