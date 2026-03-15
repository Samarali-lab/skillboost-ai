package com.samarali.skillboostai.ui.voice

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarali.skillboostai.data.datastore.AppSettings
import com.samarali.skillboostai.data.db.dao.VoiceNoteDao
import com.samarali.skillboostai.data.db.entities.VoiceNoteEntity
import com.samarali.skillboostai.domain.llm.LocalLlmEngine
import com.samarali.skillboostai.domain.templates.VoiceSummaryEngine
import com.samarali.skillboostai.ui.components.GenerationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VoiceUiState(
    val transcript: String = "",
    val summary: String = "",
    val isRecording: Boolean = false,
    val isLoading: Boolean = false,
    val selectedMode: GenerationMode = GenerationMode.TEMPLATES,
    val aiEnabled: Boolean = false,
    val error: String? = null,
    val permissionRequired: Boolean = false,
)

class VoiceViewModel(
    private val voiceNoteDao: VoiceNoteDao,
    private val summaryEngine: VoiceSummaryEngine,
    private val llmEngine: LocalLlmEngine,
    private val appSettings: AppSettings,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceUiState())
    val uiState: StateFlow<VoiceUiState> = _uiState.asStateFlow()

    val history = voiceNoteDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var speechRecognizer: SpeechRecognizer? = null

    init {
        viewModelScope.launch {
            appSettings.aiEnabled.collect { enabled ->
                _uiState.update { it.copy(aiEnabled = enabled) }
            }
        }
    }

    fun update(block: VoiceUiState.() -> VoiceUiState) = _uiState.update(block)

    fun setMode(mode: GenerationMode) = _uiState.update { it.copy(selectedMode = mode) }

    fun startListening(recognizer: SpeechRecognizer) {
        speechRecognizer = recognizer
        _uiState.update { it.copy(isRecording = true, error = null, transcript = "") }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                _uiState.update { it.copy(isRecording = false) }
            }

            override fun onError(error: Int) {
                _uiState.update { it.copy(isRecording = false, error = "Speech recognition error: $error") }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                _uiState.update { it.copy(transcript = text, isRecording = false) }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                if (partial.isNotBlank()) {
                    _uiState.update { it.copy(transcript = partial) }
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        recognizer.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _uiState.update { it.copy(isRecording = false) }
    }

    fun summarise() {
        val state = _uiState.value
        if (state.transcript.isBlank()) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val result = when (state.selectedMode) {
                    GenerationMode.TEMPLATES -> summaryEngine.summarise(
                        VoiceSummaryEngine.SummaryInput(transcript = state.transcript)
                    )
                    GenerationMode.AI -> llmEngine.generate("Summarise the following transcript concisely:\n\n${state.transcript}")
                }
                _uiState.update { it.copy(summary = result, isLoading = false) }
                voiceNoteDao.insert(
                    VoiceNoteEntity(transcript = state.transcript, summary = result)
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun deleteNote(id: Long) = viewModelScope.launch { voiceNoteDao.deleteById(id) }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
    }
}
